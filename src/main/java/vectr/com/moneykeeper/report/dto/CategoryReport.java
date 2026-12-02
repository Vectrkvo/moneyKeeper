package vectr.com.moneykeeper.report.dto;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

/**
 * Expense breakdown by category for one month. {@code empty} is true when the month has no
 * expenses at all, so the view can show a message instead of an empty chart.
 */
public record CategoryReport(
        YearMonth month,
        BigDecimal total,
        List<ReportSlice> slices,
        boolean empty) {
}
