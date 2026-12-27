package app.view.components.calendar;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.Locale;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * Día del calendario
 */
public class DayCell extends VBox {

    private static final Locale LOCALE = Locale.ENGLISH;

    private final Label weekdayLabel;
    private final Label dayLabel;

    private boolean today;
    private LocalDate date;
    private boolean selected;
    private boolean goalDay;
    private Timeline blink;

    public DayCell(boolean showWeekday) {
        getStyleClass().add("calendar-day-cell");
        setAlignment(Pos.TOP_LEFT);

        if(showWeekday) {
            weekdayLabel = new Label();
            weekdayLabel.getStyleClass().add("calendar-day-weekday");
            getChildren().add(weekdayLabel);
        }   else    {
            weekdayLabel = null;
        }

        dayLabel = new Label();
        dayLabel.getStyleClass().add("calendar-day-number");
        getChildren().add(dayLabel);
    }

    public void update(LocalDate date, boolean isToday, boolean outsideMonth) {
        this.date = date;
        this.today = isToday;
        dayLabel.setText(String.valueOf(date.getDayOfMonth()));

        if(weekdayLabel != null)
            weekdayLabel.setText(date.getDayOfWeek().getDisplayName(TextStyle.SHORT, LOCALE));
 
        getStyleClass().removeAll("calendar-day-cell-today", "calendar-day-cell-outside");
        if(isToday)
            getStyleClass().add("calendar-day-cell-today");
        if(outsideMonth)
            getStyleClass().add("calendar-day-cell-outside");

        updateBlinkState();
    }

    public LocalDate getDate() {
        return date;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;

        getStyleClass().remove("calendar-day-cell-selected");
        if(selected)
            getStyleClass().add("calendar-day-cell-selected");
    }

    public boolean isSelected() {
        return selected;
    }

    public void setGoalDeadline(boolean goalDay) {
        this.goalDay = goalDay;
 
        getStyleClass().remove("calendar-goal-day");
        if(goalDay)
            getStyleClass().add("calendar-goal-day");
 
        updateBlinkState();
    }
 
    private void updateBlinkState() {
        boolean shouldBlink = today && goalDay;
 
        if(shouldBlink && blink == null) {
            blink = new Timeline(new KeyFrame(Duration.ZERO, new KeyValue(opacityProperty(), 1.0)),
                new KeyFrame(Duration.seconds(2.0), new KeyValue(opacityProperty(), 0.90)),
                new KeyFrame(Duration.seconds(1.0), new KeyValue(opacityProperty(), 0.30))
            );

            blink.setCycleCount(Timeline.INDEFINITE);
            blink.play();
        } else if(!shouldBlink && blink != null) {
            blink.stop();
            blink = null;
            setOpacity(1.0);
        }
    }
}
