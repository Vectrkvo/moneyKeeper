package vectr.com.moneykeeper.report.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import vectr.com.moneykeeper.report.dto.CategoryReport;
import vectr.com.moneykeeper.report.dto.ReportSlice;
import vectr.com.moneykeeper.transaction.dto.CategoryOption;
import vectr.com.moneykeeper.transaction.dto.OperationRequest;
import vectr.com.moneykeeper.transaction.repository.OperationRepository;
import vectr.com.moneykeeper.transaction.service.CategoryService;
import vectr.com.moneykeeper.transaction.service.OperationService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.data.Offset.offset;

@SpringBootTest
@ActiveProfiles("test")
class ReportServiceTest {

    private static final YearMonth MARCH = YearMonth.of(2025, 3);

    @Autowired
    private ReportService reportService;

    @Autowired
    private OperationService operationService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private OperationRepository operationRepository;

    @BeforeEach
    void cleanUp() {
        operationRepository.deleteAll();
    }

    private Long category(String name, boolean expense) {
        return categoryService.findActiveOptions().stream()
                .filter(option -> option.name().equals(name) && option.expense() == expense)
                .findFirst()
                .map(CategoryOption::id)
                .orElseThrow(() -> new AssertionError("Категория не найдена: " + name));
    }

    private void add(String amount, LocalDate date, Long categoryId) {
        OperationRequest request = new OperationRequest();
        request.setAmount(new BigDecimal(amount));
        request.setOccurredOn(date);
        request.setCategoryId(categoryId);
        operationService.add(request);
    }

    @Test
    void expenseReport_severalCategories_aggregatesAndSortsByTotalDescending() {
        add("1000.00", MARCH.atDay(2), category("Еда", true));
        add("500.00", MARCH.atDay(9), category("Еда", true));
        add("300.00", MARCH.atDay(5), category("Топливо и транспорт", true));
        add("2000.00", MARCH.atDay(7), category("Книги", true));

        CategoryReport report = reportService.expenseReport(MARCH);

        assertThat(report.empty()).isFalse();
        assertThat(report.total()).isEqualByComparingTo("3800.00");
        assertThat(report.slices()).extracting(ReportSlice::name)
                .containsExactly("Книги", "Еда", "Топливо и транспорт");
        assertThat(report.slices().get(1).total()).isEqualByComparingTo("1500.00");
    }

    @Test
    void expenseReport_severalCategories_percentsSumToAboutHundred() {
        add("1000.00", MARCH.atDay(2), category("Еда", true));
        add("500.00", MARCH.atDay(9), category("Топливо и транспорт", true));
        add("250.00", MARCH.atDay(5), category("Книги", true));

        CategoryReport report = reportService.expenseReport(MARCH);

        BigDecimal sum = report.slices().stream()
                .map(ReportSlice::percent)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        assertThat(sum.doubleValue()).isCloseTo(100.0, offset(0.2));
    }

    @Test
    void expenseReport_monthWithoutOperations_isEmpty() {
        CategoryReport report = reportService.expenseReport(YearMonth.of(2024, 1));

        assertThat(report.empty()).isTrue();
        assertThat(report.slices()).isEmpty();
        assertThat(report.total()).isEqualByComparingTo("0");
    }

    @Test
    void expenseReport_singleCategory_hasFullPercentAndNoArcPath() {
        add("750.00", MARCH.atDay(12), category("Еда", true));

        CategoryReport report = reportService.expenseReport(MARCH);

        assertThat(report.slices()).hasSize(1);
        ReportSlice slice = report.slices().getFirst();
        assertThat(slice.percent()).isEqualByComparingTo("100.0");
        assertThat(slice.pathD()).isNull();
    }

    @Test
    void expenseReport_operationsOutsideMonth_areExcluded() {
        add("100.00", MARCH.minusMonths(1).atEndOfMonth(), category("Еда", true));
        add("200.00", MARCH.atDay(1), category("Еда", true));
        add("300.00", MARCH.plusMonths(1).atDay(1), category("Еда", true));

        CategoryReport report = reportService.expenseReport(MARCH);

        assertThat(report.total()).isEqualByComparingTo("200.00");
        assertThat(report.slices()).hasSize(1);
    }

    @Test
    void incomeReport_severalCategories_aggregatesAndSortsByTotalDescending() {
        add("90000.00", MARCH.atDay(10), category("Зарплата", false));
        add("5000.00", MARCH.atDay(15), category("Фриланс", false));
        add("10000.00", MARCH.atDay(20), category("Зарплата", false));
        add("400.00", MARCH.atDay(11), category("Еда", true));

        CategoryReport report = reportService.incomeReport(MARCH);

        assertThat(report.empty()).isFalse();
        assertThat(report.total()).isEqualByComparingTo("105000.00");
        assertThat(report.slices()).extracting(ReportSlice::name)
                .containsExactly("Зарплата", "Фриланс");
        assertThat(report.slices().getFirst().total()).isEqualByComparingTo("100000.00");
    }

    @Test
    void incomeReport_monthWithoutIncome_isEmpty() {
        add("400.00", MARCH.atDay(11), category("Еда", true));

        CategoryReport report = reportService.incomeReport(MARCH);

        assertThat(report.empty()).isTrue();
        assertThat(report.slices()).isEmpty();
    }

    @Test
    void incomeReport_expenseOperations_areExcluded() {
        add("90000.00", MARCH.atDay(10), category("Зарплата", false));
        add("400.00", MARCH.atDay(11), category("Еда", true));

        CategoryReport report = reportService.incomeReport(MARCH);

        assertThat(report.total()).isEqualByComparingTo("90000.00");
        assertThat(report.slices()).extracting(ReportSlice::name).containsExactly("Зарплата");
    }

    @Test
    void expenseReport_incomeOperations_areExcluded() {
        add("90000.00", MARCH.atDay(10), category("Зарплата", false));
        add("400.00", MARCH.atDay(11), category("Еда", true));

        CategoryReport report = reportService.expenseReport(MARCH);

        assertThat(report.total()).isEqualByComparingTo("400.00");
        assertThat(report.slices()).extracting(ReportSlice::name).containsExactly("Еда");
    }
}
