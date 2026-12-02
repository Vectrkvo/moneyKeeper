package vectr.com.moneykeeper.transaction.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import vectr.com.moneykeeper.transaction.dto.OperationRequest;
import vectr.com.moneykeeper.transaction.model.Operation;
import vectr.com.moneykeeper.transaction.model.OperationKind;
import vectr.com.moneykeeper.transaction.service.CategoryService;
import vectr.com.moneykeeper.transaction.service.OperationService;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class OperationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private OperationService operationService;

    @Autowired
    private CategoryService categoryService;

    @Test
    void list_noMonth_rendersCurrentMonthWithCategories() throws Exception {
        mockMvc.perform(get("/operations"))
                .andExpect(status().isOk())
                .andExpect(view().name("operations/list"))
                .andExpect(model().attributeExists("summary", "form", "categories"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Новая операция")));
    }

    @Test
    void root_redirectsToOperations() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/operations"));
    }

    @Test
    void edit_existingOperation_opensModalWithValues() throws Exception {
        OperationRequest request = new OperationRequest();
        request.setAmount(new BigDecimal("123.45"));
        request.setOccurredOn(LocalDate.of(2025, 3, 8));
        request.setKind(OperationKind.EXPENSE);
        request.setCategoryId(categoryService.findOptions(OperationKind.EXPENSE).getFirst().id());
        request.setComment("аптека");
        Operation saved = operationService.add(request);

        mockMvc.perform(get("/operations/{id}/edit", saved.getId()))
                .andExpect(status().isOk())
                .andExpect(view().name("operations/list"))
                .andExpect(model().attributeExists("editing"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Редактирование операции")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("08.03.2025")));
    }

    @Test
    void edit_unknownOperation_fails() throws Exception {
        mockMvc.perform(get("/operations/{id}/edit", 999_999L))
                .andExpect(status().isOk())
                .andExpect(view().name("error/view"));
    }
}
