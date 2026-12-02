package vectr.com.moneykeeper.transaction.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vectr.com.moneykeeper.transaction.dto.OperationRequest;
import vectr.com.moneykeeper.transaction.dto.OperationView;
import vectr.com.moneykeeper.transaction.dto.PeriodSummary;
import vectr.com.moneykeeper.transaction.model.Category;
import vectr.com.moneykeeper.transaction.model.Operation;
import vectr.com.moneykeeper.transaction.model.OperationKind;
import vectr.com.moneykeeper.transaction.repository.OperationRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OperationService {

    private final OperationRepository operationRepository;
    private final CategoryService categoryService;

    /**
     * Saves a new operation. The amount is stored as given by the user: it is validated
     * as strictly positive in the request DTO, and the direction comes from the chosen kind.
     */
    @Transactional
    public Operation add(OperationRequest request) {
        Category category = categoryService.getRequired(request.getCategoryId());
        if (request.getKind() != null && category.getKind() != request.getKind()) {
            throw new IllegalArgumentException(
                    "Категория «" + category.getName() + "» недоступна для типа «" + request.getKind().getDisplayName() + "»");
        }
        String comment = request.getComment() == null || request.getComment().isBlank()
                ? null
                : request.getComment().trim();
        Operation operation = new Operation(request.getAmount(), request.getOccurredOn(), category, comment);
        return operationRepository.save(operation);
    }

    public PeriodSummary summary(YearMonth month) {
        LocalDate from = month.atDay(1);
        LocalDate to = month.atEndOfMonth();
        List<OperationView> operations = operationRepository.findBetween(from, to).stream()
                .map(OperationView::from)
                .toList();
        BigDecimal income = operationRepository.sumByKindBetween(OperationKind.INCOME, from, to);
        BigDecimal expense = operationRepository.sumByKindBetween(OperationKind.EXPENSE, from, to);
        return new PeriodSummary(from, to, income, expense, operations);
    }

    @Transactional
    public void delete(Long id) {
        operationRepository.deleteById(id);
    }

    public Operation getRequired(Long id) {
        return operationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Операция не найдена: " + id));
    }

    /**
     * Updates amount, category and comment of an existing operation.
     * The date is intentionally left untouched: it decides which period the record belongs to,
     * so moving a record between months is a separate (future) operation.
     */
    @Transactional
    public Operation update(Long id, OperationRequest request) {
        Operation operation = getRequired(id);
        Category category = categoryService.getRequired(request.getCategoryId());
        if (request.getKind() != null && category.getKind() != request.getKind()) {
            throw new IllegalArgumentException(
                    "Категория «" + category.getName() + "» недоступна для типа «" + request.getKind().getDisplayName() + "»");
        }
        String comment = request.getComment() == null || request.getComment().isBlank()
                ? null
                : request.getComment().trim();
        operation.update(request.getAmount(), operation.getOccurredOn(), category, comment);
        return operation;
    }
}
