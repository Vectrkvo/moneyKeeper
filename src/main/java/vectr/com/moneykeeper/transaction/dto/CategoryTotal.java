package vectr.com.moneykeeper.transaction.dto;

import java.math.BigDecimal;

/**
 * Sum of operations for one category over a period. Built by the JPQL constructor
 * expression in {@code OperationRepository.sumByCategoryBetween}.
 */
public record CategoryTotal(Long categoryId, String name, BigDecimal total) {
}
