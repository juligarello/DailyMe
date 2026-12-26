package infrastructure.config;

import core.model.Goal;
import core.model.Milestone;
import core.model.Task;
import infrastructure.persistence.JdbcGoalRepository;
import infrastructure.persistence.JdbcMilestoneRepository;
import infrastructure.persistence.JdbcTaskCompletionLogRepository;
import infrastructure.persistence.JdbcTaskRepository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DatabaseConnectionTest {

    @TempDir
    Path dir;

    @BeforeEach
    void use() {
        System.setProperty("dailyme.db", dir.resolve("sub/test.db").toString());
    }

    @AfterEach
    void restore() {
        System.clearProperty("dailyme.db");
    }

    @Test
    void test1() {
        DatabaseConnection.initialize();

        assertTrue(Files.exists(DatabaseConnection.databasePath()));
        assertTrue(new JdbcTaskRepository().findAll().isEmpty());
    }

    @Test
    void test2() {
        var goals = new JdbcGoalRepository();
        var tasks = new JdbcTaskRepository();
        var log = new JdbcTaskCompletionLogRepository();
        LocalDate today = LocalDate.of(2026, 12, 26);

        Goal goal = goals.insert(new Goal(null, "Meta", today, today.plusDays(30), null));
        Task task = tasks.insert(new Task(null, "Leer", goal.getId(), true, null));

        Goal saved = goals.findById(goal.getId()).orElseThrow();
        assertEquals(today, saved.getStartDate());
        assertNotNull(saved.getCreatedAt());

        log.markCompleted(task.getId(), today);
        log.markCompleted(task.getId(), today);
        assertEquals(List.of(today), log.findCompletionDates(task.getId()));

        goals.deleteById(goal.getId());
        assertNull(tasks.findById(task.getId()).orElseThrow().getGoalId());

        tasks.deleteById(task.getId());
        assertTrue(log.findCompletionDates(task.getId()).isEmpty());
    }

    @Test
    void test3() {
        var milestones = new JdbcMilestoneRepository();
        LocalDate date = LocalDate.of(2027, 1, 15);

        Milestone saved = milestones.insert(new Milestone(null, "Viaje", null, date, null));

        assertNotNull(saved.getId());
        assertEquals(date, milestones.findById(saved.getId()).orElseThrow().getEventDate());
    }
}