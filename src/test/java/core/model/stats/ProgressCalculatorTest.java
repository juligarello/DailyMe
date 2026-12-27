package core.model.stats;

import core.model.Task;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class ProgressCalculatorTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 26);
    private static final LocalDate WEEK_START = TODAY.minusDays(6);

    private static Task task(long id, boolean active, LocalDate created) {
        return new Task(id, "Task " + id, null, active, created.atStartOfDay());
    }

    private static Set<LocalDate> lastDays(int count) {
        return IntStream.range(0, count).mapToObj(TODAY::minusDays).collect(Collectors.toSet());
    }

    @Test
    void addsUpTheCompletionsOfActiveTasks() {
        LocalDate old = TODAY.minusMonths(2);
        var calculator = new ProgressCalculator(List.of(task(1, true, old), task(2, true, old),
                task(3, true, old), task(4, true, old), task(5, false, old)),
                Map.of(1L, lastDays(6), 2L, lastDays(4), 3L, lastDays(5), 4L, lastDays(2), 5L, lastDays(7)), TODAY);

        var week = calculator.between(WEEK_START, TODAY);

        assertEquals(17, week.completedDays());
        assertEquals(28, week.possibleDays());
        assertEquals(60.71, week.percentage(), 0.01);
        assertEquals(1, week.mostCompleted().task().getId());
        assertEquals(4, week.leastCompleted().task().getId());
    }

    @Test
    void aNewTaskOnlyCountsSinceItWasCreated() {
        var calculator = new ProgressCalculator(List.of(task(1, true, TODAY.minusDays(1))), Map.of(1L, lastDays(1)), TODAY);

        var week = calculator.between(WEEK_START, TODAY);

        assertEquals(1, week.completedDays());
        assertEquals(2, week.possibleDays());
    }

    @Test
    void aMarkBeforeCreationMovesTheStartAndFutureDaysDoNotCount() {
        var calculator = new ProgressCalculator(List.of(task(1, true, TODAY)), Map.of(1L, lastDays(3)), TODAY);

        var progress = calculator.between(WEEK_START, TODAY.plusDays(10));

        assertEquals(3, progress.completedDays());
        assertEquals(3, progress.possibleDays());
    }
}
