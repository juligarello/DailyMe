package app.view;

import app.view.components.Sidebar;
import app.view.components.TitleBar;
import javafx.css.PseudoClass;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

/**
 * Layout principal
 */
public class MainView {

    private static final PseudoClass MAXIMIZED = PseudoClass.getPseudoClass("maximized");
    private final BorderPane root;
    private final Label contentLabel;

    public MainView(Stage stage) {
        root = new BorderPane();
        root.getStyleClass().add("app-frame");
        root.setTop(new TitleBar(stage));

        WindowManager.maximizedProperty().addListener((obs, wasMaximized, isMaximized) -> root.pseudoClassStateChanged(MAXIMIZED, isMaximized));

        contentLabel = new Label();
        contentLabel.getStyleClass().add("app-content-text");

        BorderPane content = new BorderPane(contentLabel);

        Sidebar sidebar = new Sidebar(this::navigateTo);
        root.setLeft(sidebar);
        root.setCenter(content);

        navigateTo("home");
    }

    public Parent getRoot() {
        return root;
    }

    private void navigateTo(String sectionId) {
        contentLabel.setText(sectionLabel(sectionId));
    }

    private String sectionLabel(String sectionId) {
        return switch(sectionId) {
            case "home" -> "0";
            case "calendar" -> "1";
            case "stat" -> "2";
            case "task" -> "3";
            case "settings" -> "9";
            default -> sectionId;
        };
    }
}
