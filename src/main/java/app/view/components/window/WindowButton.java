package app.view.components.window;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.control.Button;

public class WindowButton extends Button {

    public WindowButton(String symbol, EventHandler<ActionEvent> action, String... styleClasses) {
        super(symbol);
        getStyleClass().addAll(styleClasses);

        setFocusTraversable(false);
        setOnAction(action);
    }
}
