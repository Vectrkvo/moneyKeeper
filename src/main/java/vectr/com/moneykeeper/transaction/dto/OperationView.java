package vectr.com.moneykeeper.transaction.dto;

import vectr.com.moneykeeper.transaction.model.Operation;
import vectr.com.moneykeeper.transaction.model.OperationKind;

import java.math.BigDecimal;
import java.time.LocalDate;

public record OperationView(
        Long id,
        BigDecimal amount,
        LocalDate occurredOn,
        String categoryName,
        boolean expense,
        String kindLabel,
        String comment) {

    public static OperationView from(Operation operation) {
        return new OperationView(
                operation.getId(),
                operation.getAmount(),
                operation.getOccurredOn(),
                operation.getCategory().getName(),
                operation.getKind() == OperationKind.EXPENSE,
                operation.getKind().getDisplayName(),
                operation.getComment());
    }
}
