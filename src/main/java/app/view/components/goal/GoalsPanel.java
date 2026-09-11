package app.view.components.goal;

import core.model.Goal;
import core.model.Task;
import core.repository.GoalRepository;
import core.repository.TaskRepository;
import infrastructure.persistence.JdbcGoalRepository;
import infrastructure.persistence.JdbcTaskRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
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

    private final GoalRepository goalRepository = new JdbcGoalRepository();
    private final TaskRepository taskRepository = new JdbcTaskRepository();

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
        List<Task> allTasks = safeFindAllTasks();

        GoalFormDialog.show(ownerWindow(), null, null, null, allTasks, Set.of()).ifPresent(result -> {
            try {
                Goal goal = new Goal();
                goal.setTitle(result.title());
                goal.setStartDate(result.startDate());
                goal.setDeadline(result.deadline());
                goal = goalRepository.insert(goal);

                applyTaskLinks(goal.getId(), Set.of(), result.selectedTaskIds());
                reload();
            } catch(RuntimeException e) {
                showErrorAlert("The goal could not be created", e);
            }
        });
    }

    private void openEditDialog(Goal goal) {
        List<Task> allTasks = safeFindAllTasks();
        Set<Long> linkedTaskIds;
        try {
            linkedTaskIds = taskRepository.findByGoalId(goal.getId()).stream().map(Task::getId).collect(Collectors.toSet());
        } catch(RuntimeException e) {
            showErrorAlert("The linked tasks could not be loaded", e);
            return;
        }

        GoalFormDialog.show(ownerWindow(), goal.getTitle(), goal.getStartDate(), goal.getDeadline(), allTasks, linkedTaskIds).ifPresent(result -> {
            try {
                goal.setTitle(result.title());
                goal.setStartDate(result.startDate());
                goal.setDeadline(result.deadline());
                goalRepository.update(goal);

                applyTaskLinks(goal.getId(), linkedTaskIds, result.selectedTaskIds());
                reload();
            } catch(RuntimeException e) {
                showErrorAlert("The goal could not be saved", e);
            }
        });
    }

    private void confirmDelete(Goal goal) {
        boolean confirmed = ConfirmDialog.show(ownerWindow(), "Delete goal",
                "¿Delete \"" + goal.getTitle() + "\"? The linked tasks are left without this goal.", "Delete");

        if(confirmed) {
            try {
                goalRepository.deleteById(goal.getId());
                reload();
            } catch(RuntimeException e) {
                showErrorAlert("The goal could not be deleted", e);
            }
        }
    }

    private void applyTaskLinks(Long goalId, Set<Long> previouslyLinked, Set<Long> nowSelected) {
        for(Long taskId : previouslyLinked) {
            if(!nowSelected.contains(taskId))
                setTaskGoal(taskId, null);
        }
        for(Long taskId : nowSelected) {
            if(!previouslyLinked.contains(taskId))
                setTaskGoal(taskId, goalId);
        }
    }

    private void setTaskGoal(Long taskId, Long goalId) {
        taskRepository.findById(taskId).ifPresent(task -> {
            task.setGoalId(goalId);
            taskRepository.update(task);
        });
    }

    private List<Task> safeFindAllTasks() {
        try {
            return taskRepository.findAll();
        } catch(RuntimeException e) {
            e.printStackTrace();
            return List.of();
        }
    }

    private void reload() {
        List<Goal> goals;
        try {
            goals = goalRepository.findAll();
        } catch(RuntimeException e) {
            e.printStackTrace();
            listBox.getChildren().setAll(errorLabel);
            errorLabel.setText("Could not connect to the database (" + rootMessage(e) + "). Check the console for details.");
            onDeadlinesChanged.accept(Set.of());

            return;
        }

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

    private void showErrorAlert(String message, RuntimeException e) {
        e.printStackTrace();

        Alert alert = new Alert(AlertType.ERROR, message + "\n\n" + rootMessage(e), ButtonType.OK);
        alert.setHeaderText(null);
        alert.initOwner(ownerWindow());
        alert.showAndWait();
    }

    private String rootMessage(Throwable e) {
        Throwable cause = e;
        while(cause.getCause() != null) {
            cause = cause.getCause();
        }
        return cause.getMessage() != null ? cause.getMessage() : cause.getClass().getSimpleName();
    }

    private Window ownerWindow() {
        return getScene() != null ? getScene().getWindow() : null;
    }
}