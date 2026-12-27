package app.view.components.task;

import app.controller.TaskController;
import app.view.components.goal.ConfirmDialog;
import app.view.components.window.AlertUtil;
import core.model.Task;

import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;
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
 * Barra lateral de gestión de tasks (alta, edición y baja).
 * No conoce el repositorio: toda la persistencia pasa por TaskController.
 */
public class TaskSidePanel extends VBox {

    private final TaskController controller;

    private final VBox listBox = new VBox();
    private final Label emptyLabel = new Label("You haven't added any tasks yet");
    private final Consumer<List<Task>> onTasksChanged;

    public TaskSidePanel(TaskController controller, Consumer<List<Task>> onTasksChanged) {
        this.controller = controller;
        this.onTasksChanged = onTasksChanged;

        getStyleClass().add("tasks-side-panel");

        Label heading = new Label("Tasks");
        heading.getStyleClass().add("goals-panel-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button addButton = new Button("Add task");
        addButton.getStyleClass().add("goals-add-button");
        addButton.setOnAction(e -> openCreateDialog());

        HBox header = new HBox(heading, spacer, addButton);
        header.getStyleClass().add("goals-panel-header");
        header.setAlignment(Pos.CENTER_LEFT);

        emptyLabel.getStyleClass().add("goals-empty-label");
        listBox.getStyleClass().add("goals-list");

        ScrollPane listScroll = new ScrollPane(listBox);
        listScroll.getStyleClass().add("goals-list-scroll");
        listScroll.setFitToWidth(true);
        listScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        listScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        VBox.setVgrow(listScroll, Priority.ALWAYS);

        getChildren().addAll(header, listScroll);

        reload();
    }

    private void openCreateDialog() {
        TaskFormDialog.show(ownerWindow(), null).ifPresent(name ->
                controller.createTask(name, this::reload, e -> AlertUtil.showError(ownerWindow(), "The task could not be created", e)));
    }

    private void openEditDialog(Task task) {
        TaskFormDialog.show(ownerWindow(), task.getName()).ifPresent(name ->
                controller.renameTask(task, name, this::reload, e -> AlertUtil.showError(ownerWindow(), "The task could not be saved", e)));
    }

    private void toggleActive(Task task) {
        controller.setActive(task, !task.isActive(), this::reload, e -> AlertUtil.showError(ownerWindow(), "The task could not be updated", e));
    }

    private void confirmDelete(Task task) {
        boolean confirmed = ConfirmDialog.show(ownerWindow(), "Delete task",
                "¿Delete \"" + task.getName() + "\"? Its history of completed days will be lost too.", "Delete");

        if(confirmed)
            controller.deleteTask(task, this::reload, e -> AlertUtil.showError(ownerWindow(), "The task could not be deleted", e));
    }

    private void reload() {
        controller.loadTasks(this::applyTasks, this::showLoadError);
    }

    private void applyTasks(List<Task> tasks) {
        listBox.getChildren().clear();
        if(tasks.isEmpty()) {
            listBox.getChildren().add(emptyLabel);
        }   else    {
            List<Task> sorted = tasks.stream().sorted(Comparator.comparing(Task::isActive).reversed()).toList();
            for(Task task : sorted) {
                listBox.getChildren().add(new TaskListItem(task, this::toggleActive, this::openEditDialog, this::confirmDelete));
            }
        }

        onTasksChanged.accept(tasks);
    }

    private void showLoadError(Throwable e) {
        e.printStackTrace();

        Label errorLabel = new Label("Could not connect to the database (" + AlertUtil.rootMessage(e) + "). Check the console for details.");
        errorLabel.getStyleClass().add("goals-error-label");
        listBox.getChildren().setAll(errorLabel);

        onTasksChanged.accept(List.of());
    }

    private Window ownerWindow() {
        return getScene() != null ? getScene().getWindow() : null;
    }
}
