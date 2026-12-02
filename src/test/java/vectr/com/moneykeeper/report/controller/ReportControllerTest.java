package vectr.com.moneykeeper.report.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ReportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void report_noMonth_rendersReportsViewWithModel() throws Exception {
        mockMvc.perform(get("/reports"))
                .andExpect(status().isOk())
                .andExpect(view().name("reports/list"))
                .andExpect(model().attributeExists("report", "month", "prevMonth", "nextMonth"));
    }

    @Test
    void report_invalidMonth_fallsBackToCurrentMonth() throws Exception {
        mockMvc.perform(get("/reports").param("month", "bad"))
                .andExpect(status().isOk())
                .andExpect(view().name("reports/list"))
                .andExpect(model().attributeExists("report"));
    }
}
