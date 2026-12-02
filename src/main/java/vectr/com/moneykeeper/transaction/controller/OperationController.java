package vectr.com.moneykeeper.transaction.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vectr.com.moneykeeper.transaction.dto.OperationEditForm;
import vectr.com.moneykeeper.transaction.dto.OperationRequest;
import vectr.com.moneykeeper.transaction.model.Operation;
import vectr.com.moneykeeper.transaction.model.OperationKind;
import vectr.com.moneykeeper.transaction.service.CategoryService;
import vectr.com.moneykeeper.transaction.service.OperationService;

import java.time.LocalDate;
import java.time.YearMonth;

@Controller
@RequestMapping("/operations")
@RequiredArgsConstructor
public class OperationController {

    private final OperationService operationService;
    private final CategoryService categoryService;

    @GetMapping
    public String list(@RequestParam(required = false) String month, Model model) {
        YearMonth period = parseMonth(month);
        model.addAttribute("summary", operationService.summary(period));
        model.addAttribute("month", period.toString());
        model.addAttribute("prevMonth", period.minusMonths(1).toString());
        model.addAttribute("nextMonth", period.plusMonths(1).toString());
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", emptyForm(period));
        }
        model.addAttribute("categories", categoryService.findActiveOptions());
        return "operations/list";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") OperationRequest form,
                         BindingResult bindingResult,
                         @RequestParam(required = false) String month,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            YearMonth period = parseMonth(month);
            model.addAttribute("summary", operationService.summary(period));
            model.addAttribute("month", period.toString());
            model.addAttribute("prevMonth", period.minusMonths(1).toString());
            model.addAttribute("nextMonth", period.plusMonths(1).toString());
            model.addAttribute("categories", categoryService.findActiveOptions());
            return "operations/list";
        }
        operationService.add(form);
        redirectAttributes.addFlashAttribute("saved", true);
        String target = month == null || month.isBlank() ? null : "?month=" + month;
        return target == null ? "redirect:/operations" : "redirect:/operations" + target;
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, @RequestParam(required = false) String month, Model model) {
        YearMonth period = parseMonth(month);
        Operation operation = operationService.getRequired(id);
        model.addAttribute("summary", operationService.summary(period));
        model.addAttribute("month", period.toString());
        model.addAttribute("prevMonth", period.minusMonths(1).toString());
        model.addAttribute("nextMonth", period.plusMonths(1).toString());
        model.addAttribute("categories", categoryService.findActiveOptions());
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", emptyForm(period));
        }
        model.addAttribute("editing", OperationEditForm.from(
                operation, categoryService.findOptions(operation.getKind())));
        return "operations/list";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("editForm") OperationRequest editForm,
                         BindingResult bindingResult,
                         @RequestParam(required = false) String month,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            YearMonth period = parseMonth(month);
            Operation operation = operationService.getRequired(id);
            model.addAttribute("summary", operationService.summary(period));
            model.addAttribute("month", period.toString());
            model.addAttribute("prevMonth", period.minusMonths(1).toString());
            model.addAttribute("nextMonth", period.plusMonths(1).toString());
            model.addAttribute("categories", categoryService.findActiveOptions());
            model.addAttribute("form", emptyForm(period));
            model.addAttribute("editErrors", bindingResult);
            model.addAttribute("editing", new OperationEditForm(
                    id,
                    editForm.getAmount() == null ? "" : editForm.getAmount().toPlainString(),
                    editForm.getOccurredOn(),
                    operation.getOccurredOn().format(OperationEditForm.LABEL),
                    editForm.getKind(),
                    editForm.getKind() == OperationKind.EXPENSE,
                    editForm.getCategoryId(),
                    editForm.getComment(),
                    categoryService.findOptions(operation.getKind())));
            model.addAttribute(BindingResult.MODEL_KEY_PREFIX + "editForm", bindingResult);
            return "operations/list";
        }
        operationService.update(id, editForm);
        redirectAttributes.addFlashAttribute("updated", true);
        return month == null || month.isBlank() ? "redirect:/operations" : "redirect:/operations?month=" + month;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, @RequestParam(required = false) String month) {
        operationService.delete(id);
        return month == null || month.isBlank() ? "redirect:/operations" : "redirect:/operations?month=" + month;
    }

    private OperationRequest emptyForm(YearMonth period) {
        OperationRequest request = new OperationRequest();
        YearMonth current = YearMonth.now();
        // Default date is "today" when the shown month contains it, otherwise the 1st of that month.
        request.setOccurredOn(period.equals(current) ? LocalDate.now() : period.atDay(1));
        request.setKind(OperationKind.EXPENSE);
        return request;
    }

    private YearMonth parseMonth(String month) {
        if (month == null || month.isBlank()) {
            return YearMonth.now();
        }
        return YearMonth.parse(month);
    }
}
