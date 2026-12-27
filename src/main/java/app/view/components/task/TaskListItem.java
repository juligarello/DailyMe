package app.view.components.task;

import app.view.components.Icons;
import core.model.Task;

import java.util.function.Consumer;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

/**
 * Menú de opciones.
 */
public class TaskListItem extends HBox {

    public TaskListItem(Task task, Consumer<Task> onToggleActive, Consumer<Task> onEdit, Consumer<Task> onDelete) {
        getStyleClass().addAll("goal-list-item", "task-list-item");
        setAlignment(Pos.CENTER_LEFT);
        setSpacing(8);

        Label name = new Label(task.getName());
        name.getStyleClass().add("goal-list-item-title");
        name.setMinWidth(0);
        name.setWrapText(true);
        name.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(name, Priority.ALWAYS);
        if(!task.isActive())
            getStyleClass().add("task-list-item-inactive");

        MenuButton menu = new MenuButton();
        menu.setGraphic(Icons.of("icon-more"));
        menu.getStyleClass().add("task-menu");
        menu.setMinWidth(Region.USE_PREF_SIZE);
        menu.setAccessibleText("Options for " + task.getName());

        MenuItem edit = new MenuItem("Edit", Icons.of("icon-edit"));
        edit.setOnAction(e -> onEdit.accept(task));

        MenuItem toggle = new MenuItem(task.isActive() ? "Pause" : "Resume",
                Icons.of(task.isActive() ? "icon-pause" : "icon-play"));
        toggle.setOnAction(e -> onToggleActive.accept(task));

        MenuItem delete = new MenuItem("Delete", Icons.of("icon-delete"));
        delete.getStyleClass().add("task-menu-delete");
        delete.setOnAction(e -> onDelete.accept(task));

        menu.getItems().addAll(edit, toggle, delete);
        getChildren().addAll(name, menu);
    }
}
