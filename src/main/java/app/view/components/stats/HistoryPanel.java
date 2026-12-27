package app.view.components.stats;

import core.model.stats.ProgressCalculator;
import core.model.stats.PeriodStatistics;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.VBox;
import java.time.LocalDate;
import java.time.Month;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Historial en tres niveles: mapa de calor de años, mapa de calor de meses y barras por día
 */
public class HistoryPanel extends VBox {

    private static final Locale LOCALE = Locale.ENGLISH;

    private final Button backButton = new Button("Back");
    private final Label title = new Label();

    private ProgressCalculator calculator;
    private LocalDate today;
    private Integer year;
    private Month month;

    public HistoryPanel() {
        getStyleClass().add("stats-history");
        title.getStyleClass().add("stats-history-title");
        backButton.getStyleClass().add("goals-add-button");
        backButton.setOnAction(e -> {
            if(month != null) {
                month = null;
            }   else    {
                year = null;
            }
            render();
        });
    }

    public void setData(ProgressCalculator calculator, LocalDate today) {
        this.calculator = calculator;
        this.today = today;
        render();
    }

    private void render() {
        boolean nested = year != null;
        backButton.setVisible(nested);
        backButton.setManaged(nested);

        Node body;
        if(year == null) {
            title.setText("History: pick a year");
            body = years();
        }   else if(month == null)  {
            title.setText(year + ": pick a month");
            body = months();
        }   else    {
            title.setText(month.getDisplayName(TextStyle.FULL, LOCALE) + " " + year + ": completed tasks per day");
            body = days();
        }

        HBox header = new HBox(12, backButton, title);
        header.setAlignment(Pos.CENTER_LEFT);
        VBox.setVgrow(body, Priority.ALWAYS);
        getChildren().setAll(header, body);
    }

    private GridPane years() {
        int first = calculator.firstDay().orElse(today).getYear();
        List<Button> cells = new ArrayList<>();
        for(int y = first; y <= today.getYear(); y++) {
            int selected = y;
            cells.add(cell(String.valueOf(y), calculator.between(LocalDate.of(y, 1, 1), LocalDate.of(y, 12, 31)),
                    () -> year = selected));
        }

        return heatMap(cells, 4);
    }

    private GridPane months() {
        List<Button> cells = new ArrayList<>();
        for(Month m : Month.values()) {
            YearMonth yearMonth = YearMonth.of(year, m);
            cells.add(cell(m.getDisplayName(TextStyle.SHORT, LOCALE),
                    calculator.between(yearMonth.atDay(1), yearMonth.atEndOfMonth()), () -> month = m));
        }

        return heatMap(cells, 6);
    }

    private Button cell(String name, PeriodStatistics progress, Runnable select) {
        boolean hasData = progress.possibleDays() > 0;
        Button button = new Button(name + "\n" + (hasData ? FlameBar.format(progress.percentage()) : "-"));
        button.getStyleClass().add("heat-cell");
        button.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        button.setMinHeight(0);
        button.setDisable(!hasData);

        if(hasData && progress.completedDays() > 0) {
            String opacity = String.format(Locale.US, "%.2f", 0.15 + 0.85 * progress.percentage() / 100);
            String text = progress.percentage() > 55 ? "#121218" : "white";
            button.setStyle("-fx-background-color: rgba(53, 196, 107, " + opacity + "); -fx-text-fill: " + text + ";");
        }

        button.setOnAction(e -> {
            select.run();
            render();
        });

        return button;
    }

    private GridPane heatMap(List<Button> cells, int columns) {
        GridPane grid = new GridPane();
        grid.getStyleClass().add("heat-map");
        grid.setMinHeight(0);

        for(int i = 0; i < columns; i++) {
            ColumnConstraints column = new ColumnConstraints();
            column.setPercentWidth(100.0 / columns);
            grid.getColumnConstraints().add(column);
        }
        int rows = (cells.size() + columns - 1) / columns;
        for(int i = 0; i < Math.max(2, rows); i++) {
            RowConstraints row = new RowConstraints();
            row.setPercentHeight(100.0 / Math.max(2, rows));
            grid.getRowConstraints().add(row);
        }
        for(int i = 0; i < cells.size(); i++)
            grid.add(cells.get(i), i % columns, i / columns);

        return grid;
    }

    private BarChart<String, Number> days() {
        CategoryAxis x = new CategoryAxis();
        int max = Math.max(1, calculator.activeCount());
        NumberAxis y = new NumberAxis(0, max, Math.max(1, Math.ceil(max / 5.0)));
        y.setMinorTickVisible(false);

        BarChart<String, Number> chart = new BarChart<>(x, y);
        chart.getStyleClass().add("stats-chart");
        chart.setAnimated(false);
        chart.setLegendVisible(false);
        chart.setCategoryGap(4);
        chart.setMinHeight(0);

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        YearMonth yearMonth = YearMonth.of(year, month);
        List<String> texts = new ArrayList<>();
        for(int day = 1; day <= yearMonth.lengthOfMonth(); day++) {
            LocalDate date = yearMonth.atDay(day);
            PeriodStatistics progress = calculator.between(date, date);
            series.getData().add(new XYChart.Data<>(String.valueOf(day), progress.completedDays()));
            texts.add(month.getDisplayName(TextStyle.SHORT, LOCALE) + " " + day + ": "
                    + progress.completedDays() + " of " + progress.possibleDays() + " tasks");
        }
        chart.getData().add(series);

        for(int i = 0; i < texts.size(); i++) {
            Tooltip tooltip = FlameBar.tooltip(texts.get(i));
            Tooltip.install(series.getData().get(i).getNode(), tooltip);
        }

        return chart;
    }
}
