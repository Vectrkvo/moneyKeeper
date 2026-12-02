package vectr.com.moneykeeper.config;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * Renders domain errors inside the desktop shell instead of a raw stack trace page.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public String handleIllegalArgument(IllegalArgumentException exception,
                                        HttpServletRequest request,
                                        Model model) {
        model.addAttribute("status", 400);
        model.addAttribute("error", "Некорректный запрос");
        model.addAttribute("message", exception.getMessage());
        model.addAttribute("path", request.getRequestURI());
        return "error/view";
    }
}
