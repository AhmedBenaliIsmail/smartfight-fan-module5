package tn.smartfight.services;

import tn.smartfight.database.DBConnection;
import tn.smartfight.models.EventScheduleItem;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class EventScheduleService {

    private final Connection conn;

    public EventScheduleService() {
        this.conn = DBConnection.getInstance();
    }

    /**
     * Returns all schedule items for a given event, ordered by scheduled time.
     */
    public List<EventScheduleItem> getScheduleByEvent(int eventId) {
        List<EventScheduleItem> list = new ArrayList<>();
        String sql = """
                SELECT id, event_id, title, scheduled_time, duration_min, notes
                FROM event_schedule
                WHERE event_id = ?
                ORDER BY scheduled_time ASC
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapEventScheduleItem(rs));
            }
        } catch (SQLException e) {
            System.err.println("[EventScheduleService] getScheduleByEvent: " + e.getMessage());
        }
        return list;
    }

    /**
     * Returns a single schedule item by ID.
     */
    public EventScheduleItem getScheduleItemById(int id) {
        String sql = """
                SELECT id, event_id, title, scheduled_time, duration_min, notes
                FROM event_schedule
                WHERE id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapEventScheduleItem(rs);
            }
        } catch (SQLException e) {
            System.err.println("[EventScheduleService] getScheduleItemById: " + e.getMessage());
        }
        return null;
    }

    /**
     * Creates a new schedule item and returns generated ID.
     */
    public int createScheduleItem(EventScheduleItem item) {
        String sql = """
                INSERT INTO event_schedule (event_id, title, scheduled_time, duration_min, notes)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, item.getEventId());
            ps.setString(2, item.getTitle());
            ps.setTimestamp(3, Timestamp.valueOf(item.getScheduledTime()));
            ps.setInt(4, item.getDurationMin());
            ps.setString(5, item.getNotes());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("[EventScheduleService] createScheduleItem: " + e.getMessage());
        }
        return -1;
    }

    /**
     * Updates an existing schedule item.
     */
    public boolean updateScheduleItem(EventScheduleItem item) {
        String sql = """
                UPDATE event_schedule
                SET title = ?, scheduled_time = ?, duration_min = ?, notes = ?
                WHERE id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, item.getTitle());
            ps.setTimestamp(2, Timestamp.valueOf(item.getScheduledTime()));
            ps.setInt(3, item.getDurationMin());
            ps.setString(4, item.getNotes());
            ps.setInt(5, item.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[EventScheduleService] updateScheduleItem: " + e.getMessage());
        }
        return false;
    }

    /**
     * Deletes a schedule item by ID.
     */
    public boolean deleteScheduleItem(int id) {
        String sql = "DELETE FROM event_schedule WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[EventScheduleService] deleteScheduleItem: " + e.getMessage());
        }
        return false;
    }

    // ── Mapping ──────────────────────────────────────────────────────────────
    private EventScheduleItem mapEventScheduleItem(ResultSet rs) throws SQLException {
        return new EventScheduleItem(
                rs.getInt("id"),
                rs.getInt("event_id"),
                rs.getString("title"),
                rs.getTimestamp("scheduled_time").toLocalDateTime(),
                rs.getInt("duration_min"),
                rs.getString("notes")
        );
    }
}

