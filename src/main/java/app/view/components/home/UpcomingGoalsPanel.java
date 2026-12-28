package app.view.components.home;

import core.model.Goal;

import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Derecha del inicio: recordatorio de las goals activas más cercanas a vencer
 */
class UpcomingGoalsPanel extends VBox {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH);

    private final VBox list = new VBox(8);

    UpcomingGoalsPanel() {
        getStyleClass().add("home-side");

        Label heading = new Label("Upcoming goals");
        heading.getStyleClass().add("home-title");

        ScrollPane scroll = new ScrollPane(list);
        scroll.getStyleClass().add("home-scroll");
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        getChildren().addAll(heading, scroll);
    }

    void show(List<Goal> goals, LocalDate today) {
        list.getChildren().clear();

        if(goals.isEmpty()) {
            Label empty = new Label("No active goals");
            empty.getStyleClass().add("home-muted");
            list.getChildren().add(empty);
        }

        for(Goal goal : goals) {
            Label title = new Label(goal.getTitle());
            title.getStyleClass().add("home-item-name");
            title.setWrapText(true);

            Label deadline = new Label(goal.getDeadline().format(FORMAT) + ", " + remaining(goal.daysLeft(today)));
            deadline.getStyleClass().add("home-muted");

            VBox item = new VBox(4, title, deadline);
            item.getStyleClass().add("home-item");
            list.getChildren().add(item);
        }
    }

    private String remaining(long days) {
        if(days == 0)
            return "due today";
        if(days == 1)
            return "1 day left";

        return days + " days left";
    }
}
