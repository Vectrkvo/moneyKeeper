package vectr.com.moneykeeper;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import vectr.com.moneykeeper.transaction.dto.CategoryOption;
import vectr.com.moneykeeper.transaction.model.OperationKind;
import vectr.com.moneykeeper.transaction.service.CategoryService;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class MoneyKeeperApplicationTests {

    @Autowired
    private CategoryService categoryService;

    @Test
    void contextLoads_seedsDefaultCategories() {
        List<CategoryOption> options = categoryService.findActiveOptions();

        assertThat(options).isNotEmpty();
        assertThat(options).extracting(CategoryOption::name)
                .contains("Еда", "Топливо и транспорт", "Коммунальные платежи", "Книги", "Прочее", "Зарплата");
    }

    @Test
    void migratedCategories_booksIsExpenseCategory() {
        List<CategoryOption> expenses = categoryService.findOptions(OperationKind.EXPENSE);

        assertThat(expenses).extracting(CategoryOption::name).contains("Книги");
        assertThat(expenses).allMatch(CategoryOption::expense);
    }
}
