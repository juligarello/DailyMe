package app.view.components.window;

import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.stage.Window;

public final class AlertUtil {

    private AlertUtil() {}

    public static void showError(Window owner, String message, Throwable cause) {
        cause.printStackTrace();

        Alert alert = new Alert(AlertType.ERROR, message + "\n\n" + rootMessage(cause), ButtonType.OK);
        alert.setHeaderText(null);
        alert.initOwner(owner);
        alert.showAndWait();
    }

    public static String rootMessage(Throwable e) {
        Throwable cause = e;
        while(cause.getCause() != null) {
            cause = cause.getCause();
        }
        return cause.getMessage() != null ? cause.getMessage() : cause.getClass().getSimpleName();
    }
}
