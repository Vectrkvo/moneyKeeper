package vectr.com.moneykeeper.transaction.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vectr.com.moneykeeper.transaction.dto.CategoryTotal;
import vectr.com.moneykeeper.transaction.model.Operation;
import vectr.com.moneykeeper.transaction.model.OperationKind;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface OperationRepository extends JpaRepository<Operation, Long> {

    @Query("""
            select o from Operation o
            where o.occurredOn between :from and :to
            order by o.occurredOn desc, o.id desc
            """)
    List<Operation> findBetween(@Param("from") LocalDate from, @Param("to") LocalDate to);

    @Query("select o from Operation o order by o.occurredOn desc, o.id desc")
    List<Operation> findRecent(Pageable pageable);

    @Query("""
            select coalesce(sum(o.amount), 0) from Operation o
            where o.category.kind = :kind and o.occurredOn between :from and :to
            """)
    BigDecimal sumByKindBetween(@Param("kind") OperationKind kind,
                                @Param("from") LocalDate from,
                                @Param("to") LocalDate to);

    /**
     * Totals per category of the given kind for the period, largest first.
     */
    @Query("""
            select new vectr.com.moneykeeper.transaction.dto.CategoryTotal(c.id, c.name, sum(o.amount))
            from Operation o join o.category c
            where c.kind = :kind and o.occurredOn between :from and :to
            group by c.id, c.name
            order by sum(o.amount) desc, c.name asc
            """)
    List<CategoryTotal> sumByCategoryBetween(@Param("kind") OperationKind kind,
                                             @Param("from") LocalDate from,
                                             @Param("to") LocalDate to);
}
