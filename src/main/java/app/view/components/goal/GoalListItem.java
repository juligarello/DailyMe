package app.view.components.goal;

import app.view.components.Icons;
import core.model.Goal;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.time.format.DateTimeFormatter;
import java.util.function.Consumer;

/**
 * Fila de la lista de goals
 */
public class GoalListItem extends HBox {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("d MMM");

    public GoalListItem(Goal goal, Consumer<Goal> onEdit, Consumer<Goal> onDelete) {
        getStyleClass().add("goal-list-item");
        setAlignment(Pos.CENTER_LEFT);
        setSpacing(12);

        Label title = new Label(goal.getTitle());
        title.getStyleClass().add("goal-list-item-title");
        Label dates = new Label(goal.getStartDate().format(DATE_FORMAT) + " – " + goal.getDeadline().format(DATE_FORMAT));
        dates.getStyleClass().add("goal-list-item-dates");

        VBox text = new VBox(2, title, dates);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button editButton = new Button();
        editButton.setGraphic(Icons.of("icon-edit"));
        editButton.getStyleClass().add("goal-icon-button");
        editButton.setAccessibleText("Edit " + goal.getTitle());
        editButton.setOnAction(e -> onEdit.accept(goal));

        Button deleteButton = new Button();
        deleteButton.setGraphic(Icons.of("icon-delete"));
        deleteButton.getStyleClass().addAll("goal-icon-button", "goal-icon-button-delete");
        deleteButton.setAccessibleText("Delete " + goal.getTitle());
        deleteButton.setOnAction(e -> onDelete.accept(goal));

        getChildren().addAll(text, spacer, editButton, deleteButton);
    }
}
