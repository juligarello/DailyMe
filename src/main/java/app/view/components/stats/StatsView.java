package app.view.components.stats;

import app.controller.StatsController;
import app.controller.StatsController.StatsData;
import app.view.components.window.AlertUtil;
import core.model.stats.ProgressCalculator;
import core.model.stats.PeriodStatistics;
import core.model.stats.TaskStatistics;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import java.time.LocalDate;
import java.util.Map;
import java.util.function.Function;

/**
 * Sección de stats: panel fijo (sin scroll) con el progreso total, el historial
 * y las tasks menos y más cumplidas del período elegido
 */
public class StatsView extends VBox {

    private enum Period {
        WEEK("7 days", "last 7 days", today -> today.minusDays(6)),
        MONTH("Month", "this month", today -> today.withDayOfMonth(1)),
        YEAR("Year", "this year", today -> today.withDayOfYear(1));

        private final String label;
        private final String description;
        private final Function<LocalDate, LocalDate> start;

        Period(String label, String description, Function<LocalDate, LocalDate> start) {
            this.label = label;
            this.description = description;
            this.start = start;
        }
    }

    private final StatsController controller = new StatsController();

    private final Label totalLabel = new Label();
    private final Label detailLabel = new Label();
    private final FlameBar bar = new FlameBar();
    private final HistoryPanel history = new HistoryPanel();
    private final Label leastName = new Label();
    private final Label leastDetail = new Label();
    private final Label mostName = new Label();
    private final Label mostDetail = new Label();

    private Period period = Period.WEEK;
    private ProgressCalculator calculator;
    private Map<Long, String> goalTitles = Map.of();
    private LocalDate today = LocalDate.now();

    public StatsView() {
        getStyleClass().add("stats-view");

        Label heading = new Label("Stats");
        heading.getStyleClass().add("goals-panel-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(6, heading, spacer);
        header.setAlignment(Pos.CENTER_LEFT);

        ToggleGroup group = new ToggleGroup();
        for(Period option : Period.values()) {
            ToggleButton button = new ToggleButton(option.label);
            button.getStyleClass().add("stats-period");
            button.setToggleGroup(group);
            button.setSelected(option == period);
            button.setOnAction(e -> {
                button.setSelected(true);
                period = option;
                render();
            });
            header.getChildren().add(button);
        }

        totalLabel.getStyleClass().add("stats-total");
        detailLabel.getStyleClass().add("stats-muted");
        VBox total = new VBox(6, totalLabel, detailLabel, bar);
        total.setAlignment(Pos.CENTER);

        HBox cards = new HBox(16,
                card("Least completed", leastName, leastDetail, "stats-least"),
                card("Most completed", mostName, mostDetail, "stats-most"));

        VBox.setVgrow(history, Priority.ALWAYS);
        getChildren().addAll(header, total, history, cards);

        sceneProperty().addListener((obs, old, scene) -> {
            if(scene != null)
                reload();
        });
    }

    private VBox card(String title, Label name, Label detail, String styleClass) {
        Label heading = new Label(title);
        heading.getStyleClass().add("stats-muted");
        name.getStyleClass().addAll("stats-card-name", styleClass);
        detail.getStyleClass().add("stats-muted");

        VBox card = new VBox(2, heading, name, detail);
        card.getStyleClass().add("stats-card");
        card.setAlignment(Pos.CENTER);
        card.setPrefWidth(0);
        HBox.setHgrow(card, Priority.ALWAYS);

        return card;
    }

    private void reload() {
        controller.load(this::apply,
                e -> AlertUtil.showError(getScene() != null ? getScene().getWindow() : null, "The stats could not be loaded", e));
    }

    private void apply(StatsData data) {
        today = LocalDate.now();
        goalTitles = data.goalTitles();
        calculator = new ProgressCalculator(data.tasks(), data.completions(), today);
        history.setData(calculator, today);
        render();
    }

    private void render() {
        if(calculator == null)
            return;

        PeriodStatistics progress = calculator.between(period.start.apply(today), today);
        bar.setProgress(progress);

        if(progress.possibleDays() == 0) {
            totalLabel.setText("0%");
            detailLabel.setText("Add or activate a task in Tasks to see your progress");
        }   else    {
            totalLabel.setText(FlameBar.format(progress.percentage()));
            detailLabel.setText(progress.completedDays() + " of " + progress.possibleDays() + " completions, " + period.description);
        }

        TaskStatistics least = progress.leastCompleted();
        TaskStatistics most = progress.mostCompleted();

        if(progress.allTied()) {
            showCard(leastName, leastDetail, null, "All tasks are tied");
            showCard(mostName, mostDetail, null, "All tasks are tied");
            return;
        }

        showCard(leastName, leastDetail, progress.tasks().size() > 1 ? least : null, "Needs two active tasks");
        showCard(mostName, mostDetail, most, "No data yet");
    }

    private void showCard(Label name, Label detail, TaskStatistics item, String emptyText) {
        if(item == null) {
            name.setText("-");
            detail.setText(emptyText);

            return;
        }

        name.setText(item.task().getName());
        String goal = item.task().getGoalId() != null ? goalTitles.get(item.task().getGoalId()) : null;
        detail.setText(FlameBar.format(item.percentage()) + " (" + item.completedDays() + " of " + item.possibleDays() + " days)"
                + (goal != null ? ", goal: " + goal : ""));
    }
}
