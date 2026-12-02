package vectr.com.moneykeeper.report.dto;

import java.math.BigDecimal;

/**
 * One sector of the category pie chart plus the data shown in the legend table.
 *
 * @param pathD      SVG path of the sector; {@code null} when the sector is the whole circle
 *                   (a single category), in which case the view draws a {@code <circle>}
 * @param colorIndex index into the {@code --slice-N} palette
 */
public record ReportSlice(
        Long categoryId,
        String name,
        BigDecimal total,
        BigDecimal percent,
        int colorIndex,
        String pathD,
        String totalLabel,
        String percentLabel) {
}
