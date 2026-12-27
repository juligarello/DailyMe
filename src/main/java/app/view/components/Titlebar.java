package app.view.components;

import app.view.MainWindow;
import app.view.components.window.WindowControls;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.stage.Stage;

public class Titlebar extends HBox {

    private double dragX;
    private double dragY;

    public Titlebar(Stage stage) {
        Region spacer = new Region();
        HBox left = buildTitle();
        WindowControls controls = new WindowControls(stage);

        HBox.setHgrow(spacer, Priority.ALWAYS);

        getChildren().addAll(left, spacer, controls);
        getStyleClass().add("title-bar");

        setAlignment(Pos.CENTER_LEFT);
        setPrefHeight(40);

        enableDrag(stage);
        enableDoubleClick(stage);
    }

    private void enableDrag(Stage stage) {
        addEventHandler(MouseEvent.MOUSE_PRESSED, e -> {
            dragX = e.getScreenX() - stage.getX();
            dragY = e.getScreenY() - stage.getY();
        });

        addEventHandler(MouseEvent.MOUSE_DRAGGED, e -> {
            if(!MainWindow.isMaximized()) {
                stage.setX(e.getScreenX() - dragX);
                stage.setY(e.getScreenY() - dragY);
            }
        });
    }

    private void enableDoubleClick(Stage stage) {
        setOnMouseClicked(e -> {
            if(e.getClickCount() == 2) {
                MainWindow.toggleMaximize(stage);
            }
        });
    }

    private HBox buildTitle() {
        ImageView icon = new ImageView(new Image(getClass().getResource("/images/app-icon-32.png").toExternalForm()));

        icon.setFitHeight(18);
        icon.setFitWidth(18);

        Label title = new Label("DailyMe");
        title.getStyleClass().add("bar-text");

        HBox box = new HBox(14, icon, title);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPadding(new Insets(0,0,0,14));

        return box;
    }
}
