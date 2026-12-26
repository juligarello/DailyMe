package infrastructure.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import core.exception.PersistenceException;
import core.model.Goal;
import core.repository.GoalRepository;
import infrastructure.config.DatabaseConnection;

public class JdbcGoalRepository implements GoalRepository {

    public Goal insert(Goal goal) {
        String sql = "INSERT INTO goal (title, start_date, deadline) VALUES (?, ?, ?) RETURNING id";

        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, goal.getTitle());
            stmt.setString(2, goal.getStartDate().toString());
            stmt.setString(3, goal.getDeadline().toString());

            try(ResultSet keys = stmt.executeQuery()) {
                if(keys.next())
                    goal.setId(keys.getLong(1));
            }

            return goal;
        } catch(SQLException e) {
            throw new PersistenceException("Error inserting the goal: " + goal.getTitle(), e);
        }
    }

    public void update(Goal goal) {
        String sql = "UPDATE goal SET title = ?, start_date = ?, deadline = ? WHERE id = ?";

        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, goal.getTitle());
            stmt.setString(2, goal.getStartDate().toString());
            stmt.setString(3, goal.getDeadline().toString());
            stmt.setLong(4, goal.getId());
            stmt.executeUpdate();
        } catch(SQLException e) {
            throw new PersistenceException("Error updating the goal with id=" + goal.getId(), e);
        }
    }

    public void deleteById(Long id) {
        String sql = "DELETE FROM goal WHERE id = ?";

        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            stmt.executeUpdate();
        } catch(SQLException e) {
            throw new PersistenceException("Error deleting the goal with id=" + id, e);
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
            throw new PersistenceException("Error searching for goal with id=" + id, e);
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
            throw new PersistenceException("Error retrieving goals", e);
        }
    }

// ---------------------------------------------------------------------------------------------------------------------------------------------------------

    private Goal mapRow(ResultSet rs) throws SQLException {
        Goal goal = new Goal();

        goal.setId(rs.getLong("id"));
        goal.setTitle(rs.getString("title"));
        goal.setStartDate(LocalDate.parse(rs.getString("start_date")));
        goal.setDeadline(LocalDate.parse(rs.getString("deadline")));
        String createdAt = rs.getString("created_at");
        goal.setCreatedAt(createdAt != null ? LocalDateTime.parse(createdAt.replace(' ', 'T')) : null);

        return goal;
    }
}