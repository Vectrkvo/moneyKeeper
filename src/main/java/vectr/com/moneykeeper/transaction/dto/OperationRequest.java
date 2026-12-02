package vectr.com.moneykeeper.transaction.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import vectr.com.moneykeeper.transaction.model.OperationKind;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class OperationRequest {

    @NotNull(message = "Укажите сумму")
    @DecimalMin(value = "0.01", message = "Сумма должна быть больше нуля")
    @Digits(integer = 13, fraction = 2, message = "Не более 13 цифр до и 2 после запятой")
    private BigDecimal amount;

    @NotNull(message = "Укажите дату")
    @PastOrPresent(message = "Дата не может быть в будущем")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate occurredOn;

    @NotNull(message = "Выберите тип")
    private OperationKind kind;

    @NotNull(message = "Выберите категорию")
    private Long categoryId;

    @Size(max = 512, message = "Комментарий не длиннее 512 символов")
    private String comment;
}
