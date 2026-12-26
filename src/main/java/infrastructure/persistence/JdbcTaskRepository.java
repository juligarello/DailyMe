package infrastructure.persistence;

import core.exception.PersistenceException;
import core.model.Task;
import core.repository.TaskRepository;
import infrastructure.config.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcTaskRepository implements TaskRepository {

    public Task insert(Task task) {
        String sql = "INSERT INTO task (name, goal_id, active) VALUES (?, ?, ?) RETURNING id";

        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, task.getName());
            setNullableLong(stmt, 2, task.getGoalId());
            stmt.setBoolean(3, task.isActive());

            try(ResultSet keys = stmt.executeQuery()) {
                if(keys.next())
                    task.setId(keys.getLong(1));
            }

            return task;
        } catch(SQLException e) {
            throw new PersistenceException("Error inserting the task: " + task.getName(), e);
        }
    }

    public void update(Task task) {
        String sql = "UPDATE task SET name = ?, goal_id = ?, active = ? WHERE id = ?";

        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, task.getName());
            setNullableLong(stmt, 2, task.getGoalId());
            stmt.setBoolean(3, task.isActive());
            stmt.setLong(4, task.getId());
            stmt.executeUpdate();
        } catch(SQLException e) {
            throw new PersistenceException("Error updating the task with id=" + task.getId(), e);
        }
    }

    public void deleteById(Long id) {
        String sql = "DELETE FROM task WHERE id = ?";

        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            stmt.executeUpdate();
        } catch(SQLException e) {
            throw new PersistenceException("Error deleting the task with id=" + id, e);
        }
    }

    public Optional<Task> findById(Long id) {
        String sql = "SELECT id, name, goal_id, active, created_at FROM task WHERE id = ?";

        try(Connection conn = DatabaseConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);

            try(ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch(SQLException e) {
            throw new PersistenceException("Error searching for task with id=" + id, e);
        }
    }

    public List<Task> findAll() {
        String sql = "SELECT id, name, goal_id, active, created_at FROM task ORDER BY created_at DESC";

        return runQuery(sql, stmt -> {});
    }

    public List<Task> findByGoalId(Long goalId) {
        String sql = "SELECT id, name, goal_id, active, created_at FROM task WHERE goal_id = ? ORDER BY created_at DESC";

        return runQuery(sql, stmt -> stmt.setLong(1, goalId));
    }

// ------------------------------------------------------------------------------------------------------------------------------------------------------

    private List<Task> runQuery(String sql, SqlBinder binder) {
        List<Task> tasks = new ArrayList<>();

        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
            binder.bind(stmt);

            try(ResultSet rs = stmt.executeQuery()) {
                while(rs.next())
                    tasks.add(mapRow(rs));
            }

            return tasks;
        } catch(SQLException e) {
            throw new PersistenceException("Error querying tasks", e);
        }
    }

    private Task mapRow(ResultSet rs) throws SQLException {
        Task task = new Task();

        task.setId(rs.getLong("id"));
        task.setName(rs.getString("name"));
        long goalId = rs.getLong("goal_id");
        task.setGoalId(rs.wasNull() ? null : goalId);
        task.setActive(rs.getBoolean("active"));
        String createdAt = rs.getString("created_at");
        task.setCreatedAt(createdAt != null ? LocalDateTime.parse(createdAt.replace(' ', 'T')) : null);

        return task;
    }

    private void setNullableLong(PreparedStatement stmt, int index, Long value) throws SQLException {
        if(value != null) {
            stmt.setLong(index, value);
        }   else    {
            stmt.setNull(index, java.sql.Types.BIGINT);
        }
    }

    @FunctionalInterface
    private interface SqlBinder {
        void bind(PreparedStatement stmt) throws SQLException;
    }
}