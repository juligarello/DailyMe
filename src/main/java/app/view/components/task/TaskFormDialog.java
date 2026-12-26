package app.view.components.task;

import app.view.components.window.DialogUtil;

import java.util.Optional;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;

/**
 * Diálogo de alta/edición de una task
 */
public final class TaskFormDialog {

    private TaskFormDialog() {}

    public static Optional<String> show(Window owner, String initialName) {
        boolean isEditing = initialName != null;

        Stage dialog = new Stage(StageStyle.TRANSPARENT);
        dialog.initOwner(owner);
        dialog.initModality(Modality.APPLICATION_MODAL);

        Label heading = new Label(isEditing ? "Edit task" : "New task");
        heading.getStyleClass().add("goal-dialog-title");

        TextField nameField = new TextField(isEditing ? initialName : "");
        nameField.setPromptText("Task name");
        nameField.getStyleClass().add("goal-field");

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

        VBox root = new VBox(14, heading, nameField, errorLabel, buttonsRow);
        root.getStyleClass().add("goal-dialog-root");
        root.setPadding(new Insets(20));
        root.setPrefWidth(320);

        @SuppressWarnings("unchecked")
        Optional<String>[] result = new Optional[]{Optional.empty()};

        cancelButton.setOnAction(e -> dialog.close());
        saveButton.setOnAction(e -> {
            String name = nameField.getText() == null ? "" : nameField.getText().trim();
            if(name.isEmpty()) {
                errorLabel.setText("Give the task a name");
                errorLabel.setVisible(true);
                errorLabel.setManaged(true);

                return;
            }

            result[0] = Optional.of(name);
            dialog.close();
        });

        Scene scene = new Scene(root);
        scene.setFill(Color.TRANSPARENT);
        scene.getStylesheets().add(TaskFormDialog.class.getResource("/css/goal.css").toExternalForm());
        scene.setOnKeyPressed(e -> {
            if(e.getCode() == KeyCode.ESCAPE)
                dialog.close();
        });

        dialog.setScene(scene);
        dialog.setOnShown(e -> DialogUtil.centerOverOwner(dialog, owner));
        dialog.showAndWait();

        return result[0];
    }
}
