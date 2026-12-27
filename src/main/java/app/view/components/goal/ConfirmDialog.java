package app.view.components.goal;

import app.view.components.window.DialogUtil;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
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

public final class ConfirmDialog {

    private ConfirmDialog() {}

    public static boolean show(Window owner, String title, String message, String confirmText) {
        Stage dialog = new Stage(StageStyle.TRANSPARENT);
        dialog.initOwner(owner);
        dialog.initModality(Modality.APPLICATION_MODAL);

        Label heading = new Label(title);
        heading.getStyleClass().add("goal-dialog-title");
        Label text = new Label(message);
        text.getStyleClass().add("goal-section-label");
        text.setWrapText(true);

        Button cancelButton = new Button("Cancel");
        cancelButton.getStyleClass().add("goal-secondary-button");
        Button confirmButton = new Button(confirmText);
        confirmButton.getStyleClass().addAll("goal-primary-button", "goal-primary-button-danger");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox buttonsRow = new HBox(cancelButton, spacer, confirmButton);

        VBox root = new VBox(14, heading, text, buttonsRow);
        root.getStyleClass().add("goal-dialog-root");
        root.setPadding(new Insets(20));
        root.setPrefWidth(340);

        boolean[] confirmed = {false};

        cancelButton.setOnAction(e -> dialog.close());
        confirmButton.setOnAction(e -> {
            confirmed[0] = true;
            dialog.close();
        });

        Scene scene = new Scene(root);
        scene.setFill(Color.TRANSPARENT);
        scene.getStylesheets().add(ConfirmDialog.class.getResource("/css/goal.css").toExternalForm());
        scene.setOnKeyPressed(e -> {
            if(e.getCode() == KeyCode.ESCAPE)
                dialog.close();
        });

        dialog.setScene(scene);
        dialog.setOnShown(e -> DialogUtil.centerOverOwner(dialog, owner));
        dialog.showAndWait();

        return confirmed[0];
    }
}
