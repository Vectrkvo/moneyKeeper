package vectr.com.moneykeeper.transaction.dto;

import vectr.com.moneykeeper.transaction.model.Operation;
import vectr.com.moneykeeper.transaction.model.OperationKind;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Everything the edit modal needs: the record being edited, its current values and
 * the category options available for its own kind.
 */
public record OperationEditForm(
        Long id,
        String amount,
        LocalDate occurredOn,
        String occurredOnLabel,
        OperationKind kind,
        boolean expense,
        Long categoryId,
        String comment,
        List<CategoryOption> categories) {

    public static final DateTimeFormatter LABEL = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    public static OperationEditForm from(Operation operation, List<CategoryOption> categories) {
        BigDecimal amount = operation.getAmount();
        return new OperationEditForm(
                operation.getId(),
                amount == null ? "" : amount.toPlainString(),
                operation.getOccurredOn(),
                operation.getOccurredOn().format(LABEL),
                operation.getKind(),
                operation.getKind() == OperationKind.EXPENSE,
                operation.getCategory().getId(),
                operation.getComment() == null ? "" : operation.getComment(),
                categories);
    }
}
