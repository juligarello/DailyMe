package app.view.components.calendar;

import app.view.components.Icons;
import app.view.components.goal.GoalsPanel;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.Locale;
import java.util.Set;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Sección de calendario
 */
public class CalendarView extends ScrollPane {

    private static final Locale LOCALE = Locale.ENGLISH;
    private static final int WEEK_ROWS = 6;
    private static final int DAYS_PER_WEEK = 7;

    private final Label monthLabel = new Label();
    private final Label yearLabel = new Label();
    private final GridPane monthGrid = new GridPane();
    private final VBox weekPanel = new VBox();

    private final DayCell[][] gridCells = new DayCell[WEEK_ROWS][DAYS_PER_WEEK];
    private final DayCell[] weekCells = new DayCell[DAYS_PER_WEEK];

    private Set<LocalDate> goalDeadlines = Set.of();
    private YearMonth displayedMonth;
    private LocalDate selectedDate;

    public CalendarView() {
        getStyleClass().add("calendar-scroll");
        setFitToWidth(true);
        setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        displayedMonth = YearMonth.now();

        BorderPane content = new BorderPane();
        content.getStyleClass().add("calendar-view");
        content.setTop(buildHeader());
        content.setCenter(buildBody());
        content.setBottom(new GoalsPanel(this::setGoalDeadlines));

        setContent(content);

        render();
    }

    private Node buildHeader() {
        Button prevMonth = navegation("icon-prev-month", "Mes anterior", () -> changeMonth(-1));
        Button nextMonth = navegation("icon-next-month", "Mes siguiente", () -> changeMonth(1));
        Button prevYear = navegation("icon-prev-year", "Año anterior", () -> changeYear(-1));
        Button nextYear = navegation("icon-next-year", "Año siguiente", () -> changeYear(1));

        monthLabel.getStyleClass().add("calendar-month-label");
        yearLabel.getStyleClass().add("calendar-year-label");

        HBox monthNav = new HBox(4, prevMonth, nextMonth, monthLabel);
        monthNav.setAlignment(Pos.CENTER_LEFT);
        HBox yearNav = new HBox(6, prevYear, yearLabel, nextYear);
        yearNav.setAlignment(Pos.CENTER_RIGHT);

        HBox header = new HBox(monthNav, spacer(), yearNav);
        header.getStyleClass().add("calendar-header");
        header.setAlignment(Pos.CENTER_LEFT);

        return header;
    }

    private Node buildBody() {
        monthGrid.setHgap(8);
        monthGrid.setVgap(8);

        for(int col = 0; col < DAYS_PER_WEEK; col++) {
            ColumnConstraints constraints = new ColumnConstraints();
            constraints.setPercentWidth(100.0 / DAYS_PER_WEEK);
            monthGrid.getColumnConstraints().add(constraints);

            Label dowLabel = new Label(LocalDate.of(2024, 1, 1).plusDays(col).getDayOfWeek().getDisplayName(TextStyle.FULL, LOCALE));
            dowLabel.getStyleClass().add("calendar-day-month");
            dowLabel.setMaxWidth(Double.MAX_VALUE);
            dowLabel.setAlignment(Pos.CENTER);
            monthGrid.add(dowLabel, col, 0);
        }

        for(int week = 0; week < WEEK_ROWS; week++) {
            for(int dow = 0; dow < DAYS_PER_WEEK; dow++) {
                DayCell cell = new DayCell(false);
                cell.setOnMouseClicked(e -> selectDate(cell.getDate()));

                gridCells[week][dow] = cell;
                monthGrid.add(cell, dow, week + 1);
            }
        }

        Label weekTitle = new Label("This week");
        weekTitle.getStyleClass().add("calendar-week-title");
        weekPanel.getStyleClass().add("calendar-week-panel");
        weekPanel.getChildren().add(weekTitle);

        for(int i = 0; i < DAYS_PER_WEEK; i++) {
            DayCell cell = new DayCell(true);
            cell.setOnMouseClicked(e -> selectDate(cell.getDate()));
            weekCells[i] = cell;
            weekPanel.getChildren().add(cell);
        }

        HBox body = new HBox(16, monthGrid, weekPanel);
        HBox.setHgrow(monthGrid, Priority.ALWAYS);

        return body;
    }

    private void render() {
        monthLabel.setText(displayedMonth.getMonth().getDisplayName(TextStyle.FULL, LOCALE));
        yearLabel.setText(String.valueOf(displayedMonth.getYear()));

        LocalDate today = LocalDate.now();
        LocalDate firstDayMonth = displayedMonth.atDay(1);
        LocalDate firstDayGrid = firstDayMonth.minusDays(firstDayMonth.getDayOfWeek().getValue() - 1);

        for(int week = 0; week < WEEK_ROWS; week++) {
            for(int dow = 0; dow < DAYS_PER_WEEK; dow++) {
                LocalDate date = firstDayGrid.plusDays(week * (long) DAYS_PER_WEEK + dow);
                DayCell cell = gridCells[week][dow];
                boolean outsideMonth = !YearMonth.from(date).equals(displayedMonth);

                cell.update(date, date.equals(today), outsideMonth);
                cell.setSelected(date.equals(selectedDate));
                cell.setGoalDeadline(goalDeadlines.contains(date));
            }
        }

        boolean isCurrentMonth = displayedMonth.equals(YearMonth.now());
        weekPanel.setVisible(isCurrentMonth);
        weekPanel.setManaged(isCurrentMonth);

        if(isCurrentMonth) {
            LocalDate monday = today.minusDays(today.getDayOfWeek().getValue() - 1);
            for(int i = 0; i < DAYS_PER_WEEK; i++) {
                LocalDate date = monday.plusDays(i);
                weekCells[i].update(date, date.equals(today), false);
                weekCells[i].setSelected(date.equals(selectedDate));
                weekCells[i].setGoalDeadline(goalDeadlines.contains(date));
            }
        }
    }

    private void setGoalDeadlines(Set<LocalDate> deadlines) {
        this.goalDeadlines = deadlines;
        render();
    }

    private void selectDate(LocalDate date) {
        selectedDate = date;
        render();
    }

    private void changeMonth(int delta) {
        displayedMonth = displayedMonth.plusMonths(delta);
        render();
    }

    private void changeYear(int delta) {
        displayedMonth = displayedMonth.plusYears(delta);
        render();
    }

    private Button navegation(String icon, String accessibleText, Runnable action) {
        Button button = new Button();
        button.setGraphic(Icons.of(icon));
        button.getStyleClass().add("calendar-nav-button");
        button.setOnAction(e -> action.run());
        button.setAccessibleText(accessibleText);

        return button;
    }

    private Region spacer() {
        Region region = new Region();
        HBox.setHgrow(region, Priority.ALWAYS);

        return region;
    }
}
