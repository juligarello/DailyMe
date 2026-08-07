package app.view.components;

import app.view.WindowManager;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

public class WindowControls extends HBox {

    public WindowControls(Stage stage) {
        WindowButton minimize = new WindowButton("–", e -> stage.setIconified(true), "bar-button");
        WindowButton maximize = new WindowButton("☐", e -> WindowManager.toggleMaximize(stage), "bar-button");
        WindowButton close = new WindowButton("✕", e -> stage.close(),"bar-button", "bar-button-close");

        getChildren().addAll(minimize, maximize, close);
    }
}