package infrastructure.persistence;

import core.exception.PersistenceException;
import core.model.Task;
import core.repository.TaskRepository;
import infrastructure.config.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcTaskRepository implements TaskRepository {

    public Task insert(Task task) {
        String sql = "INSERT INTO task (name, goal_id, active) VALUES (?, ?, ?)";

        try(Connection conn = DatabaseConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, task.getName());
            setNullableLong(stmt, 2, task.getGoalId());
            stmt.setBoolean(3, task.isActive());
            stmt.executeUpdate();

            try(ResultSet keys = stmt.getGeneratedKeys()) {
                if(keys.next())
                    task.setId(keys.getLong(1));
            }

            return task;
        } catch(SQLException e) {
            throw new PersistenceException("Error insertando la tarea: " + task.getName(), e);
        }
    }

    public void update(Task task) {
        String sql = "UPDATE task SET name = ?, goal_id = ?, active = ? WHERE id = ?";

        try(Connection conn = DatabaseConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, task.getName());
            setNullableLong(stmt, 2, task.getGoalId());
            stmt.setBoolean(3, task.isActive());
            stmt.setLong(4, task.getId());
            stmt.executeUpdate();
        } catch(SQLException e) {
            throw new PersistenceException("Error actualizando la tarea id=" + task.getId(), e);
        }
    }

    public void deleteById(Long id) {
        String sql = "DELETE FROM task WHERE id = ?";

        try(Connection conn = DatabaseConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            stmt.executeUpdate();
        } catch(SQLException e) {
            throw new PersistenceException("Error eliminando la tarea id=" + id, e);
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
            throw new PersistenceException("Error buscando la tarea id=" + id, e);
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

        try(Connection conn = DatabaseConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            binder.bind(stmt);

            try(ResultSet rs = stmt.executeQuery()) {
                while(rs.next())
                    tasks.add(mapRow(rs));
            }

            return tasks;
        } catch(SQLException e) {
            throw new PersistenceException("Error consultando tareas", e);
        }
    }

    private Task mapRow(ResultSet rs) throws SQLException {
        Task task = new Task();

        task.setId(rs.getLong("id"));
        task.setName(rs.getString("name"));
        long goalId = rs.getLong("goal_id");
        task.setGoalId(rs.wasNull() ? null : goalId);
        task.setActive(rs.getBoolean("active"));
        Timestamp createdAt = rs.getTimestamp("created_at");
        task.setCreatedAt(createdAt != null ? createdAt.toLocalDateTime() : null);

        return task;
    }

    private void setNullableLong(PreparedStatement stmt, int index, Long value) throws SQLException {
        if(value != null) {
            stmt.setLong(index, value);
        }   else    {
            stmt.setNull(index, java.sql.Types.BIGINT);
        }
    }

    /** Pequeña interfaz funcional para no repetir el try/catch de bindeo en cada query. */
    @FunctionalInterface
    private interface SqlBinder {
        void bind(PreparedStatement stmt) throws SQLException;
    }
}