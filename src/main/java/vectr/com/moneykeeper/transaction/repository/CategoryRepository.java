package vectr.com.moneykeeper.transaction.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vectr.com.moneykeeper.transaction.model.Category;
import vectr.com.moneykeeper.transaction.model.OperationKind;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<Category> findByKindAndArchivedFalseOrderBySortOrderAscNameAsc(OperationKind kind);

    List<Category> findByArchivedFalseOrderByKindAscSortOrderAscNameAsc();

    Optional<Category> findByCode(String code);
}
