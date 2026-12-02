package vectr.com.moneykeeper.report.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import vectr.com.moneykeeper.report.service.ReportService;
import vectr.com.moneykeeper.transaction.model.OperationKind;

import java.time.YearMonth;
import java.time.format.DateTimeParseException;

@Controller
@RequestMapping("/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping
    public String report(@RequestParam(required = false) String month,
                         @RequestParam(required = false, defaultValue = "EXPENSE") OperationKind kind,
                         Model model) {
        YearMonth period = parseMonth(month);
        model.addAttribute("report", reportService.categoryReport(kind, period));
        model.addAttribute("kind", kind.name());
        model.addAttribute("expenseActive", kind == OperationKind.EXPENSE);
        model.addAttribute("incomeActive", kind == OperationKind.INCOME);
        model.addAttribute("kinds", OperationKind.values());
        model.addAttribute("month", period.toString());
        model.addAttribute("prevMonth", period.minusMonths(1).toString());
        model.addAttribute("nextMonth", period.plusMonths(1).toString());
        model.addAttribute("currentTab", "reports");
        return "reports/list";
    }

    /** Invalid or missing month falls back to the current month instead of failing. */
    private YearMonth parseMonth(String month) {
        if (month == null || month.isBlank()) {
            return YearMonth.now();
        }
        try {
            return YearMonth.parse(month);
        } catch (DateTimeParseException exception) {
            return YearMonth.now();
        }
    }
}
