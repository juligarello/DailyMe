package app.view;

import app.view.components.Titlebar;
import app.view.components.calendar.CalendarView;
import app.view.components.sidebar.Sidebar;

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
    private final BorderPane content;
    private final Label contentLabel;

    private final CalendarView calendar;

    public MainView(Stage stage) {
        root = new BorderPane();
        root.getStyleClass().add("app-frame");
        root.setTop(new Titlebar(stage));

        MainWindow.maximizedProperty().addListener((obs, wasMaximized, isMaximized) -> root.pseudoClassStateChanged(MAXIMIZED, isMaximized));

        contentLabel = new Label();
        contentLabel.getStyleClass().add("app-content-text");
        content = new BorderPane(contentLabel);

        calendar = new CalendarView();

        Sidebar sidebar = new Sidebar(this::navigateTo);
        root.setLeft(sidebar);
        root.setCenter(content);

        navigateTo("home");
    }

    public Parent getRoot() {
        return root;
    }

    private void navigateTo(String sectionId) {
        switch(sectionId) {
            case "calendar" -> content.setCenter(calendar);
            case "home" -> setLabelContent("0");
            case "stat" -> setLabelContent("2");
            case "task" -> setLabelContent("3");
            case "settings" -> setLabelContent("9");
            default -> setLabelContent(sectionId);
        }
    }

    private void setLabelContent(String text) {
        contentLabel.setText(text);
        content.setCenter(contentLabel);
    }
}
