package vectr.com.moneykeeper.transaction.model;

/**
 * Direction of money movement. Expenses and incomes share one category dictionary,
 * so a category is only usable for transactions of its own kind.
 */
public enum OperationKind {

    EXPENSE("Расход"),
    INCOME("Доход");

    private final String displayName;

    OperationKind(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
