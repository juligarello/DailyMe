package app.view.components.task;

import core.model.Task;

import java.util.function.Consumer;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

/**
 * Fila de la lista de tasks
 */
public class TaskListItem extends HBox {

    public TaskListItem(Task task, Consumer<Task> onEdit, Consumer<Task> onDelete) {
        getStyleClass().add("goal-list-item");
        setAlignment(Pos.CENTER_LEFT);
        setSpacing(12);

        Label name = new Label(task.getName());
        name.getStyleClass().add("goal-list-item-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button editButton = new Button("✐");
        editButton.getStyleClass().add("goal-icon-button");
        editButton.setAccessibleText("Edit " + task.getName());
        editButton.setOnAction(e -> onEdit.accept(task));

        Button deleteButton = new Button("🗑");
        deleteButton.getStyleClass().addAll("goal-icon-button", "goal-icon-button-delete");
        deleteButton.setAccessibleText("Delete " + task.getName());
        deleteButton.setOnAction(e -> onDelete.accept(task));

        getChildren().addAll(name, spacer, editButton, deleteButton);
    }
}
