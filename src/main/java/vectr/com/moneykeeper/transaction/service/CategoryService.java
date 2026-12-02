package vectr.com.moneykeeper.transaction.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vectr.com.moneykeeper.transaction.dto.CategoryOption;
import vectr.com.moneykeeper.transaction.model.Category;
import vectr.com.moneykeeper.transaction.model.OperationKind;
import vectr.com.moneykeeper.transaction.repository.CategoryRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public List<CategoryOption> findActiveOptions() {
        return categoryRepository.findByArchivedFalseOrderByKindAscSortOrderAscNameAsc().stream()
                .map(CategoryOption::from)
                .toList();
    }

    public List<CategoryOption> findOptions(OperationKind kind) {
        return categoryRepository.findByKindAndArchivedFalseOrderBySortOrderAscNameAsc(kind).stream()
                .map(CategoryOption::from)
                .toList();
    }

    public Category getRequired(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Категория не найдена: " + id));
    }
}
