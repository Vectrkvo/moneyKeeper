package vectr.com.moneykeeper.report.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vectr.com.moneykeeper.report.dto.CategoryReport;
import vectr.com.moneykeeper.report.dto.ReportSlice;
import vectr.com.moneykeeper.transaction.dto.CategoryTotal;
import vectr.com.moneykeeper.transaction.model.OperationKind;
import vectr.com.moneykeeper.transaction.repository.OperationRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReportService {

    /** Number of colours in the CSS palette (--slice-0 .. --slice-11). */
    public static final int PALETTE_SIZE = 12;

    static final double CENTER = 100.0;
    static final double RADIUS = 90.0;
    /** Shares at or above this fraction are drawn as a full circle instead of an arc. */
    static final double FULL_CIRCLE = 0.9999;

    private static final Locale RU = Locale.forLanguageTag("ru-RU");

    private final OperationRepository operationRepository;

    public CategoryReport expenseReport(YearMonth month) {
        return categoryReport(OperationKind.EXPENSE, month);
    }

    public CategoryReport incomeReport(YearMonth month) {
        return categoryReport(OperationKind.INCOME, month);
    }

    /**
     * Breakdown by category for one month and one kind of operation. Expenses and incomes
     * differ only in the kind filter, so both reports share this code.
     */
    public CategoryReport categoryReport(OperationKind kind, YearMonth month) {
        LocalDate from = month.atDay(1);
        LocalDate to = month.atEndOfMonth();
        List<CategoryTotal> totals = operationRepository.sumByCategoryBetween(kind, from, to);

        BigDecimal total = totals.stream()
                .map(CategoryTotal::total)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        if (totals.isEmpty() || total.signum() == 0) {
            return new CategoryReport(month, total, List.of(), true);
        }

        double totalValue = total.doubleValue();
        NumberFormat money = numberFormat(2);
        NumberFormat percentFormat = numberFormat(1);

        List<ReportSlice> slices = new ArrayList<>(totals.size());
        double cumulative = 0.0;
        for (int i = 0; i < totals.size(); i++) {
            CategoryTotal row = totals.get(i);
            double share = row.total().doubleValue() / totalValue;
            BigDecimal percent = BigDecimal.valueOf(share * 100.0).setScale(1, RoundingMode.HALF_UP);

            String pathD = share >= FULL_CIRCLE
                    ? null
                    : sectorPath(cumulative, share);
            cumulative += share;

            slices.add(new ReportSlice(
                    row.categoryId(),
                    row.name(),
                    row.total().setScale(2, RoundingMode.HALF_UP),
                    percent,
                    i % PALETTE_SIZE,
                    pathD,
                    money.format(row.total()),
                    percentFormat.format(percent) + "%"));
        }
        return new CategoryReport(month, total, slices, false);
    }

    /**
     * Builds the SVG path of a pie sector: centre, line to the start point, arc clockwise
     * to the end point, close. Angles start at -90 degrees (12 o'clock).
     */
    static String sectorPath(double startShare, double share) {
        double start = -Math.PI / 2 + 2 * Math.PI * startShare;
        double end = start + 2 * Math.PI * share;
        double x1 = CENTER + RADIUS * Math.cos(start);
        double y1 = CENTER + RADIUS * Math.sin(start);
        double x2 = CENTER + RADIUS * Math.cos(end);
        double y2 = CENTER + RADIUS * Math.sin(end);
        int largeArc = share > 0.5 ? 1 : 0;
        return String.format(Locale.ROOT,
                "M %.3f,%.3f L %.3f,%.3f A %.3f,%.3f 0 %d,1 %.3f,%.3f Z",
                CENTER, CENTER, x1, y1, RADIUS, RADIUS, largeArc, x2, y2);
    }

    private static NumberFormat numberFormat(int fractionDigits) {
        NumberFormat format = NumberFormat.getNumberInstance(RU);
        format.setMinimumFractionDigits(fractionDigits);
        format.setMaximumFractionDigits(fractionDigits);
        return format;
    }
}
