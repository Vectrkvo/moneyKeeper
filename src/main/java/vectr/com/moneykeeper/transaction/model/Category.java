package vectr.com.moneykeeper.transaction.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Category dictionary entry. Categories live in the DB (not in an enum) so the user
 * can add their own without a code change; {@code archived} hides retired entries
 * while keeping historical transactions linked.
 */
@Entity
@Table(name = "category", uniqueConstraints = @UniqueConstraint(name = "uk_category_code", columnNames = "code"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Setter
    @Column(nullable = false, length = 64)
    private String code;

    @Setter
    @Column(nullable = false, length = 128)
    private String name;

    @Setter
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private OperationKind kind;

    @Setter
    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    @Setter
    @Column(nullable = false)
    private boolean archived;

    public Category(String code, String name, OperationKind kind, int sortOrder) {
        this.code = code;
        this.name = name;
        this.kind = kind;
        this.sortOrder = sortOrder;
    }
}
