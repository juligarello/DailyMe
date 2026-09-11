package infrastructure.persistence;

import core.exception.PersistenceException;
import core.model.Goal;
import core.repository.GoalRepository;
import infrastructure.config.DatabaseConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcGoalRepository implements GoalRepository {

    public Goal insert(Goal goal) {
        String sql = "INSERT INTO goal (title, start_date, deadline) VALUES (?, ?, ?)";

        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, goal.getTitle());
            stmt.setDate(2, Date.valueOf(goal.getStartDate()));
            stmt.setDate(3, Date.valueOf(goal.getDeadline()));
            stmt.executeUpdate();

            try(ResultSet keys = stmt.getGeneratedKeys()) {
                if(keys.next())
                    goal.setId(keys.getLong(1));
            }

            return goal;
        } catch(SQLException e) {
            throw new PersistenceException("Error insertando la meta: " + goal.getTitle(), e);
        }
    }

    public void update(Goal goal) {
        String sql = "UPDATE goal SET title = ?, start_date = ?, deadline = ? WHERE id = ?";

        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, goal.getTitle());
            stmt.setDate(2, Date.valueOf(goal.getStartDate()));
            stmt.setDate(3, Date.valueOf(goal.getDeadline()));
            stmt.setLong(4, goal.getId());
            stmt.executeUpdate();
        } catch(SQLException e) {
            throw new PersistenceException("Error actualizando la meta id=" + goal.getId(), e);
        }
    }

    public void deleteById(Long id) {
        String sql = "DELETE FROM goal WHERE id = ?";

        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            stmt.executeUpdate();
        } catch(SQLException e) {
            throw new PersistenceException("Error eliminando la meta id=" + id, e);
        }
    }

    public Optional<Goal> findById(Long id) {
        String sql = "SELECT id, title, start_date, deadline, created_at FROM goal WHERE id = ?";

        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);

            try(ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch(SQLException e) {
            throw new PersistenceException("Error buscando la meta id=" + id, e);
        }
    }

    public List<Goal> findAll() {
        String sql = "SELECT id, title, start_date, deadline, created_at FROM goal ORDER BY deadline ASC";

        List<Goal> goals = new ArrayList<>();
        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {
            while(rs.next())
                goals.add(mapRow(rs));

            return goals;
        } catch(SQLException e) {
            throw new PersistenceException("Error consultando metas", e);
        }
    }

// ---------------------------------------------------------------------------------------------------------------------------------------------------------

    private Goal mapRow(ResultSet rs) throws SQLException {
        Goal goal = new Goal();

        goal.setId(rs.getLong("id"));
        goal.setTitle(rs.getString("title"));
        goal.setStartDate(rs.getDate("start_date").toLocalDate());
        goal.setDeadline(rs.getDate("deadline").toLocalDate());
        Timestamp createdAt = rs.getTimestamp("created_at");
        goal.setCreatedAt(createdAt != null ? createdAt.toLocalDateTime() : null);

        return goal;
    }
}