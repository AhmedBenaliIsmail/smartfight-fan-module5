package tn.smartfight.services;

import tn.smartfight.database.DBConnection;
import tn.smartfight.models.Event;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class EventService {

    private final Connection conn;

    public EventService() {
        this.conn = DBConnection.getInstance();
    }

    /**
     * Returns all PUBLIC events, joined with venue and discipline names.
     * Ordered: upcoming first, then completed.
     */
    public List<Event> getAllPublicEvents() {
        List<Event> list = new ArrayList<>();
        String sql = """
                SELECT e.id, e.name, e.description, e.start_date, e.end_date,
                       e.status, e.visibility, e.capacity,
                       v.name AS venue_name, v.city AS venue_city,
                       d.name AS discipline_name
                FROM event e
                LEFT JOIN venue      v ON e.venue_id      = v.id
                LEFT JOIN discipline d ON e.discipline_id = d.id
                WHERE e.visibility = 'PUBLIC'
                ORDER BY
                    FIELD(e.status, 'ONGOING','SCHEDULED','COMPLETED','CANCELLED'),
                    e.start_date ASC
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapEvent(rs));
            }
        } catch (SQLException e) {
            System.err.println("[EventService] getAllPublicEvents: " + e.getMessage());
        }
        return list;
    }

    /**
     * Fetches a single event by ID.
     */
    public Event getEventById(int id) {
        String sql = """
                SELECT e.id, e.name, e.description, e.start_date, e.end_date,
                       e.status, e.visibility, e.capacity,
                       v.name AS venue_name, v.city AS venue_city,
                       d.name AS discipline_name
                FROM event e
                LEFT JOIN venue      v ON e.venue_id      = v.id
                LEFT JOIN discipline d ON e.discipline_id = d.id
                WHERE e.id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapEvent(rs);
            }
        } catch (SQLException e) {
            System.err.println("[EventService] getEventById: " + e.getMessage());
        }
        return null;
    }

    /**
     * Returns all distinct discipline names present in public events.
     */
    public List<String> getAllDisciplines() {
        List<String> list = new ArrayList<>();
        list.add("All Disciplines");
        String sql = """
                SELECT DISTINCT d.name
                FROM event e
                JOIN discipline d ON e.discipline_id = d.id
                WHERE e.visibility = 'PUBLIC'
                ORDER BY d.name
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(rs.getString("name"));
        } catch (SQLException e) {
            System.err.println("[EventService] getAllDisciplines: " + e.getMessage());
        }
        return list;
    }

    // ── Helper ───────────────────────────────────────────────────────────────

    private Event mapEvent(ResultSet rs) throws SQLException {
        Event e = new Event();
        e.setId(rs.getInt("id"));
        e.setName(rs.getString("name"));
        e.setDescription(rs.getString("description"));

        Date sd = rs.getDate("start_date");
        Date ed = rs.getDate("end_date");
        e.setStartDate(sd != null ? sd.toLocalDate() : null);
        e.setEndDate(ed   != null ? ed.toLocalDate() : null);

        e.setStatus(rs.getString("status"));
        e.setVisibility(rs.getString("visibility"));
        e.setCapacity(rs.getInt("capacity"));
        e.setVenueName(rs.getString("venue_name"));
        e.setVenueCity(rs.getString("venue_city"));
        e.setDisciplineName(rs.getString("discipline_name"));
        return e;
    }
}
