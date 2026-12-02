package vectr.com.moneykeeper.transaction.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import vectr.com.moneykeeper.transaction.dto.CategoryOption;
import vectr.com.moneykeeper.transaction.dto.OperationRequest;
import vectr.com.moneykeeper.transaction.dto.PeriodSummary;
import vectr.com.moneykeeper.transaction.model.Operation;
import vectr.com.moneykeeper.transaction.model.OperationKind;
import vectr.com.moneykeeper.transaction.repository.OperationRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
class OperationServiceTest {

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

    private CategoryOption category(String name, boolean expense) {
        return categoryService.findActiveOptions().stream()
                .filter(option -> option.name().equals(name) && option.expense() == expense)
                .findFirst()
                .orElseThrow(() -> new AssertionError("Категория не найдена: " + name));
    }

    private OperationRequest request(String amount, LocalDate date, Long categoryId) {
        OperationRequest request = new OperationRequest();
        request.setAmount(new BigDecimal(amount));
        request.setOccurredOn(date);
        request.setCategoryId(categoryId);
        request.setKind(expenseKind(categoryId));
        request.setComment("  продукты  ");
        return request;
    }

    private OperationKind expenseKind(Long categoryId) {
        return categoryService.getRequired(categoryId).getKind();
    }

    @Test
    void add_validExpense_persistsTrimmedCommentAndKind() {
        CategoryOption food = category("Еда", true);

        Operation saved = operationService.add(request("1250.50", LocalDate.of(2025, 3, 10), food.id()));

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getKind()).isEqualTo(OperationKind.EXPENSE);
        assertThat(saved.getComment()).isEqualTo("продукты");
        assertThat(operationRepository.count()).isEqualTo(1);
    }

    @Test
    void add_blankComment_storesNull() {
        CategoryOption food = category("Еда", true);
        OperationRequest request = request("10.00", LocalDate.now(), food.id());
        request.setComment("   ");

        Operation saved = operationService.add(request);

        assertThat(saved.getComment()).isNull();
    }

    @Test
    void add_unknownCategory_throws() {
        assertThatThrownBy(() -> operationService.add(request("10.00", LocalDate.now(), 999_999L)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageStartingWith("Категория не найдена");
    }

    @Test
    void add_kindDoesNotMatchCategory_throws() {
        CategoryOption food = category("Еда", true);
        OperationRequest request = request("10.00", LocalDate.now(), food.id());
        request.setKind(OperationKind.INCOME);

        assertThatThrownBy(() -> operationService.add(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("недоступна для типа");
        assertThat(operationRepository.count()).isZero();
    }

    @Test
    void summary_separatesIncomeAndExpenseWithinMonth() {
        CategoryOption food = category("Еда", true);
        CategoryOption fuel = category("Топливо и транспорт", true);
        CategoryOption salary = category("Зарплата", false);

        YearMonth month = YearMonth.of(2025, 3);
        operationService.add(request("1000.00", month.atDay(2), food.id()));
        operationService.add(request("500.00", month.atDay(15), fuel.id()));
        operationService.add(request("90000.00", month.atDay(10), salary.id()));
        operationService.add(request("777.00", month.plusMonths(1).atDay(1), food.id()));

        PeriodSummary summary = operationService.summary(month);

        assertThat(summary.income()).isEqualByComparingTo("90000.00");
        assertThat(summary.expense()).isEqualByComparingTo("1500.00");
        assertThat(summary.balance()).isEqualByComparingTo("88500.00");
        assertThat(summary.operations()).hasSize(3);
        assertThat(summary.operations().getFirst().occurredOn()).isEqualTo(month.atDay(15));
    }

    @Test
    void update_changesAmountCategoryAndComment_keepsDate() {
        CategoryOption food = category("Еда", true);
        CategoryOption fuel = category("Топливо и транспорт", true);
        LocalDate date = LocalDate.of(2025, 3, 10);
        Operation saved = operationService.add(request("100.00", date, food.id()));

        OperationRequest change = request("250.75", LocalDate.of(2025, 5, 1), fuel.id());
        change.setKind(OperationKind.EXPENSE);
        change.setComment("  заправка  ");

        Operation updated = operationService.update(saved.getId(), change);

        assertThat(updated.getId()).isEqualTo(saved.getId());
        assertThat(updated.getAmount()).isEqualByComparingTo("250.75");
        assertThat(updated.getCategory().getName()).isEqualTo("Топливо и транспорт");
        assertThat(updated.getComment()).isEqualTo("заправка");
        assertThat(updated.getOccurredOn()).isEqualTo(date);
    }

    @Test
    void update_unknownOperation_throws() {
        CategoryOption food = category("Еда", true);
        OperationRequest change = request("10.00", LocalDate.now(), food.id());

        assertThatThrownBy(() -> operationService.update(999_999L, change))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageStartingWith("Операция не найдена");
    }

    @Test
    void update_kindDoesNotMatchCategory_throwsAndKeepsOriginal() {
        CategoryOption food = category("Еда", true);
        CategoryOption food2 = category("Еда", true);
        Operation saved = operationService.add(request("100.00", LocalDate.now(), food.id()));

        OperationRequest change = request("50.00", LocalDate.now(), food2.id());
        change.setKind(OperationKind.INCOME);

        assertThatThrownBy(() -> operationService.update(saved.getId(), change))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(operationRepository.findById(saved.getId()).orElseThrow().getAmount())
                .isEqualByComparingTo("100.00");
    }

    @Test
    void summary_emptyMonth_returnsZeroSums() {
        PeriodSummary summary = operationService.summary(YearMonth.of(2024, 1));

        assertThat(summary.income()).isEqualByComparingTo("0");
        assertThat(summary.expense()).isEqualByComparingTo("0");
        assertThat(summary.operations()).isEmpty();
    }

    @Test
    void delete_existingOperation_removesIt() {
        CategoryOption food = category("Еда", true);
        Operation saved = operationService.add(request("10.00", LocalDate.now(), food.id()));

        operationService.delete(saved.getId());

        assertThat(operationRepository.findAll()).isEmpty();
    }

    @Test
    void findOptions_expenseKind_returnsOnlyExpenseCategories() {
        List<CategoryOption> expenses = categoryService.findOptions(OperationKind.EXPENSE);

        assertThat(expenses).isNotEmpty();
        assertThat(expenses).allMatch(CategoryOption::expense);
    }
}
