package infrastructure.persistence;

import core.exception.PersistenceException;
import core.repository.TaskCompletionLogRepository;
import infrastructure.config.DatabaseConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class JdbcTaskCompletionLogRepository implements TaskCompletionLogRepository {

    public void markCompleted(Long taskId, LocalDate date) {
        String sql = "INSERT IGNORE INTO task_completion_log (task_id, completed_on) VALUES (?, ?)";

        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, taskId);
            stmt.setDate(2, Date.valueOf(date));
            stmt.executeUpdate();
        } catch(SQLException e) {
            throw new PersistenceException("Error marcando completada la tarea id=" + taskId + " en " + date, e);
        }
    }

    public void unmarkCompleted(Long taskId, LocalDate date) {
        String sql = "DELETE FROM task_completion_log WHERE task_id = ? AND completed_on = ?";

        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, taskId);
            stmt.setDate(2, Date.valueOf(date));
            stmt.executeUpdate();
        } catch(SQLException e) {
            throw new PersistenceException("Error desmarcando la tarea id=" + taskId + " en " + date, e);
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
                    dates.add(rs.getDate("completed_on").toLocalDate());
            }

            return dates;
        } catch(SQLException e) {
            throw new PersistenceException("Error consultando historial de la tarea id=" + taskId, e);
        }
    }
}