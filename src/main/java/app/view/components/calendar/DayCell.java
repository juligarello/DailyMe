package app.view.components.calendar;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.Locale;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/**
 * Día del calendario
 */
public class DayCell extends VBox {

    private static final Locale LOCALE = Locale.ENGLISH;

    private final Label weekdayLabel;
    private final Label dayLabel;

    private LocalDate date;
    private boolean selected;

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
        dayLabel.setText(String.valueOf(date.getDayOfMonth()));

        if(weekdayLabel != null)
            weekdayLabel.setText(date.getDayOfWeek().getDisplayName(TextStyle.SHORT, LOCALE));
 
        getStyleClass().removeAll("calendar-day-cell-today", "calendar-day-cell-outside");
        if(isToday)
            getStyleClass().add("calendar-day-cell-today");
        if(outsideMonth)
            getStyleClass().add("calendar-day-cell-outside");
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
}