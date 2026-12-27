package infrastructure.persistence;

import core.exception.PersistenceException;
import core.repository.TaskCompletionLogRepository;
import infrastructure.config.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class JdbcTaskCompletionLogRepository implements TaskCompletionLogRepository {

    public void markCompleted(Long taskId, LocalDate date) {
        String sql = "INSERT INTO task_completion_log (task_id, completed_on) VALUES (?, ?) ON CONFLICT (task_id, completed_on) DO NOTHING";

        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, taskId);
            stmt.setString(2, date.toString());
            stmt.executeUpdate();
        } catch(SQLException e) {
            throw new PersistenceException("Error marking task as completed with id=" + taskId + " en " + date, e);
        }
    }

    public void unmarkCompleted(Long taskId, LocalDate date) {
        String sql = "DELETE FROM task_completion_log WHERE task_id = ? AND completed_on = ?";

        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, taskId);
            stmt.setString(2, date.toString());
            stmt.executeUpdate();
        } catch(SQLException e) {
            throw new PersistenceException("Error unmarking task as completed with id=" + taskId + " en " + date, e);
        }
    }

    public Map<Long, Set<LocalDate>> findAllByTask() {
        String sql = "SELECT task_id, completed_on FROM task_completion_log";

        Map<Long, Set<LocalDate>> data = new HashMap<>();
        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery()) {
            while(rs.next()) {
                data.computeIfAbsent(rs.getLong("task_id"), id -> new HashSet<>())
                        .add(LocalDate.parse(rs.getString("completed_on")));
            }

            return data;
        } catch(SQLException e) {
            throw new PersistenceException("Error retrieving the completion history", e);
        }
    }

    public List<LocalDate> findCompletionDates(Long taskId) {
        String sql = "SELECT completed_on FROM task_completion_log WHERE task_id = ? ORDER BY completed_on ASC";

        List<LocalDate> dates = new ArrayList<>();
        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, taskId);

            try(ResultSet rs = stmt.executeQuery()) {
                while(rs.next())
                    dates.add(LocalDate.parse(rs.getString("completed_on")));
            }

            return dates;
        } catch(SQLException e) {
            throw new PersistenceException("Error retrieving task history with id=" + taskId, e);
        }
    }
}