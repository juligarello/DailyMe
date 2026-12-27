package app.view;

import app.view.components.Titlebar;
import app.view.components.calendar.CalendarView;
import app.view.components.sidebar.Sidebar;
import app.view.components.stats.StatsView;
import app.view.components.task.TasksView;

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
    private final TasksView tasks;
    private final StatsView stats;

    public MainView(Stage stage) {
        root = new BorderPane();
        root.getStyleClass().add("app-frame");
        root.setTop(new Titlebar(stage));

        MainWindow.maximizedProperty().addListener((obs, wasMaximized, isMaximized) -> root.pseudoClassStateChanged(MAXIMIZED, isMaximized));

        contentLabel = new Label();
        contentLabel.getStyleClass().add("app-content-text");
        content = new BorderPane(contentLabel);

        calendar = new CalendarView();
        tasks = new TasksView();
        stats = new StatsView();

        Sidebar sidebar = new Sidebar(this::navegation);
        root.setLeft(sidebar);
        root.setCenter(content);

        navegation("home");
    }

    public Parent getRoot() {
        return root;
    }

    private void navegation(String sectionId) {
        switch(sectionId) {
            case "calendar" -> content.setCenter(calendar);
            case "home" -> setLabelContent("0");
            case "stat" -> content.setCenter(stats);
            case "task" -> content.setCenter(tasks);
            case "settings" -> setLabelContent("in progress...");
            default -> setLabelContent(sectionId);
        }
    }

    private void setLabelContent(String text) {
        contentLabel.setText(text);
        content.setCenter(contentLabel);
    }
}