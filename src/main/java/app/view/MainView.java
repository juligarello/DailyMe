package app.view;

import app.view.components.TitleBar;
import javafx.scene.Parent;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

public class MainView {

    private final BorderPane root;

    public MainView(Stage stage) {
        root = new BorderPane();

        root.getStyleClass().add("app-frame");

        root.setTop(new TitleBar(stage));
    }

    public Parent getRoot() {
        return root;
    }
}
