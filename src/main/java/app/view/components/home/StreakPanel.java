package app.view.components.home;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/**
 * Centro del inicio: lugar reservado para el sistema de rachas
 */
class StreakPanel extends VBox {

    StreakPanel() {
        getStyleClass().add("home-streak");
        setAlignment(Pos.CENTER);

        Label text = new Label("Streaks, coming soon");
        text.getStyleClass().add("home-muted");
        getChildren().add(text);
    }
}
