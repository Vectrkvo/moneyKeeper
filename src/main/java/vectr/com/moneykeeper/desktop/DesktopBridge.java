package vectr.com.moneykeeper.desktop;

import javafx.print.PrinterJob;
import javafx.scene.web.WebView;
import lombok.extern.slf4j.Slf4j;

/**
 * Bridge between the HTML UI and the operating system.
 * <p>
 * JavaFX WebView does not implement {@code window.print()} at all (the call is silently
 * ignored), so the page cannot open the native print dialog on its own. The page calls
 * {@link #print()} instead, and this class opens the JavaFX print dialog, which in turn
 * uses the OS printer drivers, then sends the rendered {@link WebView} to the printer.
 */
@Slf4j
public class DesktopBridge {

    private final WebView webView;

    public DesktopBridge(WebView webView) {
        this.webView = webView;
    }

    /**
     * Called from JavaScript as {@code bridge.print()}.
     */
    public void print() {
        PrinterJob job = PrinterJob.createPrinterJob();
        if (job == null) {
            log.warn("Печать недоступна: в системе не найден ни один принтер");
            return;
        }
        boolean proceed = job.showPrintDialog(webView.getScene().getWindow());
        if (!proceed) {
            return;
        }
        try {
            // Scale the page down so the whole layout fits the printable width.
            double scale = job.getJobSettings().getPageLayout().getPrintableWidth() / webView.getWidth();
            webView.setZoom(Math.min(1.0, scale));
            if (job.printPage(webView)) {
                job.endJob();
            } else {
                job.cancelJob();
            }
        } finally {
            webView.setZoom(1.0);
        }
    }
}
