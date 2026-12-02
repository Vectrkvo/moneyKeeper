package vectr.com.moneykeeper.desktop;

import javafx.application.Application;

/**
 * Launcher for the desktop shell.
 * <p>
 * A separate class is required: when the main class extends {@link Application}, some JDK
 * launchers complain about a missing JavaFX runtime before the module path is resolved.
 */
public final class DesktopLauncher {

    private DesktopLauncher() {
    }

    public static void main(String[] args) {
        Application.launch(DesktopApplication.class, args);
    }
}
