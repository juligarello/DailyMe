package app.view.components.stats;

import core.model.stats.PeriodStatistics;
import core.model.stats.TaskStatistics;

import javafx.scene.control.Tooltip;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Barra de progreso total: un tramo por task sobre un único degradado de flama,
 * así el color avanza de blanco a violeta a medida que sube el porcentaje.
 */
public class FlameBar extends Region {

    private static final double GAP = 3;
    private static final Stop[] FLAME = {
        new Stop(0.00, Color.web("#fffbea")),
        new Stop(0.16, Color.web("#ffe45c")),
        new Stop(0.34, Color.web("#ff9a1f")),
        new Stop(0.52, Color.web("#e8362d")),
        new Stop(0.60, Color.web("#ff3d9a")),
        new Stop(0.68, Color.web("#9b3dff")),
        new Stop(0.76, Color.web("#8b3fd9")),
        new Stop(1.00, Color.web("#2f6bff"))
    };

    private final Rectangle track = new Rectangle();
    private final Rectangle clip = new Rectangle();
    private final List<Rectangle> segments = new ArrayList<>();
    private final List<Double> shares = new ArrayList<>();

    public FlameBar() {
        getStyleClass().add("flame-bar");
        track.getStyleClass().add("flame-bar-track");
        setClip(clip);
    }

    public void setProgress(PeriodStatistics progress) {
        segments.clear();
        shares.clear();
        getChildren().setAll(track);

        List<String> untouched = new ArrayList<>();
        for(TaskStatistics item : progress.tasks()) {
            if(item.completedDays() == 0) {
                untouched.add(item.task().getName());
                continue;
            }

            double contribution = progress.contributionOf(item);
            Rectangle segment = new Rectangle();
            Tooltip.install(segment, tooltip(item.task().getName() + "\n"
                    + item.completedDays() + " of " + item.possibleDays() + " days (" + format(item.percentage()) + ")\n"
                    + "Adds " + format(contribution) + " to the total"));

            segment.setOnMouseEntered(e -> segments.forEach(other -> other.setOpacity(other == segment ? 1 : 0.35)));
            segment.setOnMouseExited(e -> segments.forEach(other -> other.setOpacity(1)));

            segments.add(segment);
            shares.add(contribution);
            getChildren().add(segment);
        }

        String pending = "Pending: " + format(progress.pendingPercentage());
        if(!untouched.isEmpty())
            pending += "\nNo marks yet: " + String.join(", ", untouched);
        Tooltip.install(track, tooltip(pending));

        requestLayout();
    }

    static String format(double percentage) {
        return Math.round(percentage) + "%";
    }

    static Tooltip tooltip(String text) {
        Tooltip tooltip = new Tooltip(text);
        tooltip.getStyleClass().add("stats-tooltip");
        tooltip.setShowDelay(Duration.millis(80));
        tooltip.setShowDuration(Duration.INDEFINITE);

        return tooltip;
    }

    @Override
    protected void layoutChildren() {
        double width = getWidth();
        double height = getHeight();

        clip.setWidth(width);
        clip.setHeight(height);
        clip.setArcWidth(height);
        clip.setArcHeight(height);
        track.setWidth(width);
        track.setHeight(height);

        LinearGradient flame = new LinearGradient(0, 0, width, 0, false, CycleMethod.NO_CYCLE, FLAME);
        double x = 0;
        for(int i = 0; i < segments.size(); i++) {
            double segmentWidth = width * shares.get(i) / 100;
            Rectangle segment = segments.get(i);
            segment.setX(x);

            boolean reachesEnd = x + segmentWidth >= width - 0.5;
            segment.setWidth(Math.max(1, reachesEnd ? segmentWidth : segmentWidth - GAP));
            segment.setHeight(height);
            segment.setFill(flame);
            x += segmentWidth;
        }
    }
}
