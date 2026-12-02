package vectr.com.moneykeeper.transaction.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record PeriodSummary(
        LocalDate from,
        LocalDate to,
        BigDecimal income,
        BigDecimal expense,
        List<OperationView> operations) {

    public BigDecimal balance() {
        return income.subtract(expense);
    }
}
