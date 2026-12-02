package vectr.com.moneykeeper.transaction.dto;

import vectr.com.moneykeeper.transaction.model.Category;

/**
 * Option item for the category select on the form: grouped by kind,
 * expense entries first.
 */
public record CategoryOption(Long id, String name, String kind, boolean expense) {

    public static CategoryOption from(Category category) {
        return new CategoryOption(
                category.getId(),
                category.getName(),
                category.getKind().name(),
                category.getKind() == vectr.com.moneykeeper.transaction.model.OperationKind.EXPENSE);
    }
}
