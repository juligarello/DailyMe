package app.view.components.window;

import app.view.MainWindow;

import javafx.scene.layout.HBox;
import javafx.stage.Stage;

public class WindowControls extends HBox {

    public WindowControls(Stage stage) {
        WindowButton minimize = new WindowButton("icon-minimize", e -> stage.setIconified(true), "bar-button");
        WindowButton maximize = new WindowButton("icon-maximize", e -> MainWindow.toggleMaximize(stage), "bar-button");
        WindowButton close = new WindowButton("icon-close", e -> stage.close(),"bar-button", "bar-button-close");

        minimize.setAccessibleText("Minimize");
        maximize.setAccessibleText("Maximize");
        close.setAccessibleText("Close");

        getChildren().addAll(minimize, maximize, close);
    }
}
