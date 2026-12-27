package app.view.components.goal;

import app.controller.GoalController;
import app.view.components.window.AlertUtil;
import core.model.Goal;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

/**
 * Sección de goals dentro del calendario
 */
public class GoalsPanel extends VBox {

    private final GoalController controller = new GoalController();

    private final VBox listBox = new VBox();
    private final Label emptyLabel = new Label("You haven't added any goals yet");
    private final Label errorLabel = new Label();
    private final Consumer<Set<LocalDate>> onDeadlinesChanged;

    public GoalsPanel(Consumer<Set<LocalDate>> onDeadlinesChanged) {
        this.onDeadlinesChanged = onDeadlinesChanged;

        getStyleClass().add("goals-panel");

        Label heading = new Label("Goals");
        heading.getStyleClass().add("goals-panel-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button addButton = new Button("Add goal");
        addButton.getStyleClass().add("goals-add-button");
        addButton.setOnAction(e -> openCreateDialog());

        HBox header = new HBox(heading, spacer, addButton);
        header.getStyleClass().add("goals-panel-header");
        header.setAlignment(Pos.CENTER_LEFT);

        emptyLabel.getStyleClass().add("goals-empty-label");
        errorLabel.getStyleClass().add("goals-error-label");
        listBox.getStyleClass().add("goals-list");

        ScrollPane listScroll = new ScrollPane(listBox);
        listScroll.getStyleClass().add("goals-list-scroll");
        listScroll.setFitToWidth(true);
        listScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        listScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        getChildren().addAll(header, listScroll);

        reload();
    }

    private void openCreateDialog() {
        controller.loadAllTasks(
                allTasks -> GoalFormDialog.show(ownerWindow(), null, null, null, allTasks, Set.of()).ifPresent(result ->
                        controller.createGoal(result, this::reload,
                                e -> AlertUtil.showError(ownerWindow(), "The goal could not be created", e))),
                e -> AlertUtil.showError(ownerWindow(), "The tasks could not be loaded", e));
    }

    private void openEditDialog(Goal goal) {
        controller.loadGoalEditData(goal.getId(),
                data -> GoalFormDialog.show(ownerWindow(), goal.getTitle(), goal.getStartDate(), goal.getDeadline(),
                        data.allTasks(), data.linkedTaskIds()).ifPresent(result ->
                                controller.updateGoal(goal, result, data.linkedTaskIds(), this::reload,
                                        e -> AlertUtil.showError(ownerWindow(), "The goal could not be saved", e))),
                e -> AlertUtil.showError(ownerWindow(), "The linked tasks could not be loaded", e));
    }

    private void confirmDelete(Goal goal) {
        boolean confirmed = ConfirmDialog.show(ownerWindow(), "Delete goal",
                "¿Delete \"" + goal.getTitle() + "\"? The linked tasks are left without this goal.", "Delete");

        if(confirmed)
            controller.deleteGoal(goal, this::reload, e -> AlertUtil.showError(ownerWindow(), "The goal could not be deleted", e));
    }

    private void reload() {
        controller.loadGoals(this::applyGoals, this::showLoadError);
    }

    private void applyGoals(List<Goal> goals) {
        listBox.getChildren().clear();
        if(goals.isEmpty()) {
            listBox.getChildren().add(emptyLabel);
        }   else    {
            for(Goal goal : goals) {
                listBox.getChildren().add(new GoalListItem(goal, this::openEditDialog, this::confirmDelete));
            }
        }

        Set<LocalDate> deadlines = goals.stream().map(Goal::getDeadline).collect(Collectors.toSet());
        onDeadlinesChanged.accept(deadlines);
    }

    private void showLoadError(Throwable e) {
        e.printStackTrace();

        errorLabel.setText("Could not connect to the database (" + AlertUtil.rootMessage(e) + "). Check the console for details.");
        listBox.getChildren().setAll(errorLabel);

        onDeadlinesChanged.accept(Set.of());
    }

    private Window ownerWindow() {
        return getScene() != null ? getScene().getWindow() : null;
    }
}
