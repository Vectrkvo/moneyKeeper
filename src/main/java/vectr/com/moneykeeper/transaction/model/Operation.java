package vectr.com.moneykeeper.transaction.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "operation")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Operation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Always positive; the sign is derived from the category kind. */
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Column(name = "occurred_on", nullable = false)
    private LocalDate occurredOn;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(length = 512)
    private String comment;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public Operation(BigDecimal amount, LocalDate occurredOn, Category category, String comment) {
        this.amount = amount;
        this.occurredOn = occurredOn;
        this.category = category;
        this.comment = comment;
        this.createdAt = LocalDateTime.now();
    }

    public OperationKind getKind() {
        return category.getKind();
    }

    public void update(BigDecimal amount, LocalDate occurredOn, Category category, String comment) {
        this.amount = amount;
        this.occurredOn = occurredOn;
        this.category = category;
        this.comment = comment;
    }
}
