package vectr.com.moneykeeper.desktop;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.concurrent.Worker;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.web.WebView;
import javafx.stage.Stage;
import netscape.javascript.JSObject;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.server.context.WebServerApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;
import vectr.com.moneykeeper.MoneyKeeperApplication;

/**
 * Desktop shell: starts the embedded Spring Boot server on a random local port and shows
 * the MVC UI in a JavaFX {@link WebView}. Everything runs in a single JVM, so the embedded
 * H2 database is accessed in pure embedded mode without a server process.
 */
public class DesktopApplication extends Application {

    private ConfigurableApplicationContext context;

    @Override
    public void start(Stage stage) {
        StackPane root = new StackPane(new Label("Запуск moneyKeeper…"));

        context = new SpringApplicationBuilder(MoneyKeeperApplication.class)
                .headless(false)
                .run(getParameters().getRaw().toArray(String[]::new));

        int port = ((WebServerApplicationContext) context).getWebServer().getPort();
        String baseUrl = "http://127.0.0.1:" + port;

        WebView webView = new WebView();
        // Swap the placeholder for the browser once the page has actually loaded.
        webView.getEngine().getLoadWorker().stateProperty().addListener((obs, old, state) -> {
            if (state == Worker.State.SUCCEEDED) {
                root.getChildren().setAll(webView);
            }
        });
        // window.print() is a no-op in JavaFX WebView, so the page talks to Java instead.
        webView.getEngine().getLoadWorker().stateProperty().addListener((obs, old, state) -> {
            if (state == Worker.State.SUCCEEDED) {
                JSObject window = (JSObject) webView.getEngine().executeScript("window");
                window.setMember("desktopBridge", new DesktopBridge(webView));
            }
        });
        webView.getEngine().load(baseUrl + "/");

        Scene scene = new Scene(root, 1180, 820);
        root.getChildren().setAll(webView);
        stage.setTitle("moneyKeeper — учёт расходов и доходов");
        stage.setScene(scene);
        stage.setOnCloseRequest(event -> shutdown());
        stage.show();
    }

    @Override
    public void stop() {
        shutdown();
    }

    private void shutdown() {
        if (context != null) {
            context.close();
            context = null;
        }
        Platform.exit();
    }
}
