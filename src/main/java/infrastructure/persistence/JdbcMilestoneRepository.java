package infrastructure.persistence;

import core.exception.PersistenceException;
import core.model.Milestone;
import core.repository.MilestoneRepository;
import infrastructure.config.DatabaseConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcMilestoneRepository implements MilestoneRepository {

    public Milestone insert(Milestone milestone) {
        String sql = "INSERT INTO milestone (title, description, event_date) VALUES (?, ?, ?)";

        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, milestone.getTitle());
            stmt.setString(2, milestone.getDescription());
            stmt.setDate(3, Date.valueOf(milestone.getEventDate()));
            stmt.executeUpdate();

            try(ResultSet keys = stmt.getGeneratedKeys()) {
                if(keys.next())
                    milestone.setId(keys.getLong(1));
            }

            return milestone;
        } catch(SQLException e) {
            throw new PersistenceException("Error insertando el hito: " + milestone.getTitle(), e);
        }
    }

    public void update(Milestone milestone) {
        String sql = "UPDATE milestone SET title = ?, description = ?, event_date = ? WHERE id = ?";

        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, milestone.getTitle());
            stmt.setString(2, milestone.getDescription());
            stmt.setDate(3, Date.valueOf(milestone.getEventDate()));
            stmt.setLong(4, milestone.getId());
            stmt.executeUpdate();
        } catch(SQLException e) {
            throw new PersistenceException("Error actualizando el hito id=" + milestone.getId(), e);
        }
    }

    public void deleteById(Long id) {
        String sql = "DELETE FROM milestone WHERE id = ?";

        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            stmt.executeUpdate();
        } catch(SQLException e) {
            throw new PersistenceException("Error eliminando el hito id=" + id, e);
        }
    }

    public Optional<Milestone> findById(Long id) {
        String sql = "SELECT id, title, description, event_date, created_at FROM milestone WHERE id = ?";

        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);

            try(ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch(SQLException e) {
            throw new PersistenceException("Error buscando el hito id=" + id, e);
        }
    }

    public List<Milestone> findAll() {
        return runQuery("SELECT id, title, description, event_date, created_at FROM milestone ORDER BY event_date ASC");
    }

    public List<Milestone> findUpcoming() {
        String sql = "SELECT id, title, description, event_date, created_at FROM milestone " + "WHERE event_date >= ? ORDER BY event_date ASC";

        List<Milestone> milestones = new ArrayList<>();
        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDate(1, Date.valueOf(LocalDate.now()));

            try(ResultSet rs = stmt.executeQuery()) {
                while(rs.next())
                    milestones.add(mapRow(rs));
            }

            return milestones;
        } catch(SQLException e) {
            throw new PersistenceException("Error consultando próximos hitos", e);
        }
    }

// ---------------------------------------------------------------------------------------------------------------------------------------------------------

    private List<Milestone> runQuery(String sql) {
        List<Milestone> milestones = new ArrayList<>();
        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {
            while(rs.next())
                milestones.add(mapRow(rs));

            return milestones;
        } catch(SQLException e) {
            throw new PersistenceException("Error consultando hitos", e);
        }
    }

    private Milestone mapRow(ResultSet rs) throws SQLException {
        Milestone milestone = new Milestone();

        milestone.setId(rs.getLong("id"));
        milestone.setTitle(rs.getString("title"));
        milestone.setDescription(rs.getString("description"));
        milestone.setEventDate(rs.getDate("event_date").toLocalDate());
        Timestamp createdAt = rs.getTimestamp("created_at");
        milestone.setCreatedAt(createdAt != null ? createdAt.toLocalDateTime() : null);

        return milestone;
    }
}