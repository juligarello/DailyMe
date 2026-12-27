package app.view.components.window;

import app.view.components.Icons;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.control.Button;

public class WindowButton extends Button {

    public WindowButton(String icon, EventHandler<ActionEvent> action, String... styleClasses) {
        setGraphic(Icons.of(icon));
        getStyleClass().addAll(styleClasses);

        setFocusTraversable(false);
        setOnAction(action);
    }
}
