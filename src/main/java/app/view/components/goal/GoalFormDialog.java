package app.view.components.goal;

import app.view.components.Icons;
import app.controller.GoalFormResult;
import app.view.components.window.DialogUtil;
import core.model.Task;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;

public final class GoalFormDialog {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private GoalFormDialog() {}

    public static Optional<GoalFormResult> show(Window owner, String initialTitle, LocalDate initialStart, LocalDate initialDeadline, List<Task> allTasks, Set<Long> linkedTaskIds) {
        boolean isEditing = initialTitle != null;

        Stage dialog = new Stage(StageStyle.TRANSPARENT);
        dialog.initOwner(owner);
        dialog.initModality(Modality.APPLICATION_MODAL);

        Label heading = new Label(isEditing ? "Edit goal" : "New goal");
        heading.getStyleClass().add("goal-dialog-title");

        TextField title = new TextField(isEditing ? initialTitle : "");
        title.setPromptText("Name of the goal");
        title.getStyleClass().add("goal-field");
        TextField startField = new TextField((initialStart != null ? initialStart : LocalDate.now()).format(DATE_FORMAT));
        TextField deadlineField = new TextField((initialDeadline != null ? initialDeadline : LocalDate.now()).format(DATE_FORMAT));
        startField.setPromptText("dd/mm/aaaa");
        deadlineField.setPromptText("dd/mm/aaaa");
        startField.getStyleClass().add("goal-field");
        deadlineField.getStyleClass().add("goal-field");

        Label startLabel = new Label("Start");
        Label deadlineLabel = new Label("End");
        startLabel.getStyleClass().add("goal-section-label");
        deadlineLabel.getStyleClass().add("goal-section-label");

        VBox startBox = new VBox(4, startLabel, startField);
        VBox deadlineBox = new VBox(4, deadlineLabel, deadlineField);
        HBox datesRow = new HBox(16, startBox, deadlineBox);

        Label tasksLabel = new Label("Link tasks (optional)");
        tasksLabel.getStyleClass().add("goal-section-label");

        Set<Long> selectedTaskIds = new HashSet<>(linkedTaskIds);
        ListView<Task> taskList = new ListView<>();
        taskList.getStyleClass().add("goal-task-list");
        taskList.getItems().setAll(allTasks);
        taskList.setPrefHeight(150);
        taskList.setCellFactory(list -> new TaskCheckCell(selectedTaskIds));

        Label errorLabel = new Label();
        errorLabel.getStyleClass().add("goal-error-label");
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        Button cancelButton = new Button("Cancel");
        cancelButton.getStyleClass().add("goal-secondary-button");
        Button saveButton = new Button(isEditing ? "Save" : "Create");
        saveButton.getStyleClass().add("goal-primary-button");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox buttonsRow = new HBox(cancelButton, spacer, saveButton);

        VBox root = new VBox(14, heading, title, datesRow, tasksLabel, taskList, errorLabel, buttonsRow);
        root.getStyleClass().add("goal-dialog-root");
        root.setPadding(new Insets(20));
        root.setPrefWidth(360);

        Optional<GoalFormResult>[] result = new Optional[]{Optional.empty()};

        cancelButton.setOnAction(e -> dialog.close());
        saveButton.setOnAction(e -> {
            String titleText = title.getText() == null ? "" : title.getText().trim();
            LocalDate start = parseDate(startField.getText());
            LocalDate deadline = parseDate(deadlineField.getText());

            String validationError = validate(titleText, startField.getText(), deadlineField.getText(), start, deadline);
            if(validationError != null) {
                errorLabel.setText(validationError);
                errorLabel.setVisible(true);
                errorLabel.setManaged(true);

                return;
            }

            result[0] = Optional.of(new GoalFormResult(titleText, start, deadline, new HashSet<>(selectedTaskIds)));
            dialog.close();
        });

        Scene scene = new Scene(root);
        scene.setFill(Color.TRANSPARENT);
        scene.getStylesheets().add(GoalFormDialog.class.getResource("/css/app.css").toExternalForm());
        scene.getStylesheets().add(GoalFormDialog.class.getResource("/css/goal.css").toExternalForm());
        scene.setOnKeyPressed(e -> {
            if(e.getCode() == KeyCode.ESCAPE)
                dialog.close();
        });

        dialog.setScene(scene);
        dialog.setOnShown(e -> DialogUtil.centerOverOwner(dialog, owner));
        dialog.showAndWait();

        return result[0];
    }

    private static String validate(String title, String startText, String deadlineText, LocalDate start, LocalDate deadline) {
        if(title.isEmpty())
            return "Give the goal a name";
        if(isBlank(startText) || isBlank(deadlineText))
            return "Fill in the start and end dates";
        if(start == null || deadline == null)
            return "Dates are in dd/mm/yyyy format";
        if(deadline.isBefore(start))
            return "The end date cannot be earlier than the start date";

        return null;
    }

    private static boolean isBlank(String text) {
        return text == null || text.isBlank();
    }

    private static LocalDate parseDate(String text) {
        if(isBlank(text))
            return null;

        try {
            return LocalDate.parse(text.trim(), DATE_FORMAT);
        } catch(DateTimeParseException e) {
            return null;
        }
    }

    private static final class TaskCheckCell extends ListCell<Task> {
        private final CheckBox checkBox = new CheckBox();
        private final Set<Long> selectedTaskIds;

        TaskCheckCell(Set<Long> selectedTaskIds) {
            this.selectedTaskIds = selectedTaskIds;
            checkBox.getStyleClass().add("goal-task-checkbox");

            Region tick = Icons.of("icon-check");
            tick.visibleProperty().bind(checkBox.selectedProperty());
            StackPane box = new StackPane(tick);
            box.getStyleClass().add("goal-task-check");
            checkBox.setGraphic(box);
            checkBox.setOnAction(e -> {
                Task task = getItem();
                if(task == null)
                    return;

                if(checkBox.isSelected())
                    selectedTaskIds.add(task.getId());
                else
                    selectedTaskIds.remove(task.getId());
            });
        }

        @Override
        protected void updateItem(Task task, boolean empty) {
            super.updateItem(task, empty);
            if(empty || task == null) {
                setGraphic(null);
                return;
            }

            checkBox.setText(task.getName());
            checkBox.setSelected(selectedTaskIds.contains(task.getId()));
            setGraphic(checkBox);
        }
    }
}
