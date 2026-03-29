package tn.smartfight.services;

import tn.smartfight.database.DBConnection;
import tn.smartfight.models.EventBooking;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class EventBookingService {

    private final Connection conn;

    public EventBookingService() {
        this.conn = DBConnection.getInstance();
    }

    /**
     * Returns all bookings for a specific event.
     */
    public List<EventBooking> getBookingsByEvent(int eventId) {
        List<EventBooking> list = new ArrayList<>();
        String sql = """
                SELECT id, event_id, user_id, booking_status, ticket_quantity, total_price,
                       ticket_type, booking_date, booking_reference, created_at, updated_at
                FROM event_booking
                WHERE event_id = ?
                ORDER BY booking_date DESC
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapEventBooking(rs));
            }
        } catch (SQLException e) {
            System.err.println("[EventBookingService] getBookingsByEvent: " + e.getMessage());
        }
        return list;
    }

    /**
     * Returns all bookings for a specific user.
     */
    public List<EventBooking> getBookingsByUser(int userId) {
        List<EventBooking> list = new ArrayList<>();
        String sql = """
                SELECT id, event_id, user_id, booking_status, ticket_quantity, total_price,
                       ticket_type, booking_date, booking_reference, created_at, updated_at
                FROM event_booking
                WHERE user_id = ? AND booking_status = 'CONFIRMED'
                ORDER BY booking_date DESC
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapEventBooking(rs));
            }
        } catch (SQLException e) {
            System.err.println("[EventBookingService] getBookingsByUser: " + e.getMessage());
        }
        return list;
    }

    /**
     * Returns single booking by ID.
     */
    public EventBooking getBookingById(int id) {
        String sql = """
                SELECT id, event_id, user_id, booking_status, ticket_quantity, total_price,
                       ticket_type, booking_date, booking_reference, created_at, updated_at
                FROM event_booking
                WHERE id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapEventBooking(rs);
            }
        } catch (SQLException e) {
            System.err.println("[EventBookingService] getBookingById: " + e.getMessage());
        }
        return null;
    }

    /**
     * Creates new event booking.
     */
    public int createBooking(EventBooking booking) {
        String sql = """
                INSERT INTO event_booking (event_id, user_id, booking_status, ticket_quantity, total_price,
                                          ticket_type, booking_date, booking_reference, created_at, updated_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, booking.getEventId());
            ps.setInt(2, booking.getUserId());
            ps.setString(3, booking.getBookingStatus());
            ps.setInt(4, booking.getTicketQuantity());
            ps.setDouble(5, booking.getTotalPrice());
            ps.setString(6, booking.getTicketType());
            ps.setDate(7, java.sql.Date.valueOf(booking.getBookingDate()));
            ps.setString(8, booking.getBookingReference());
            ps.setTimestamp(9, Timestamp.valueOf(LocalDateTime.now()));
            ps.setTimestamp(10, Timestamp.valueOf(LocalDateTime.now()));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("[EventBookingService] createBooking: " + e.getMessage());
        }
        return -1;
    }

    /**
     * Updates booking status.
     */
    public boolean updateBookingStatus(int bookingId, String status) {
        String sql = """
                UPDATE event_booking
                SET booking_status = ?, updated_at = ?
                WHERE id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            ps.setInt(3, bookingId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[EventBookingService] updateBookingStatus: " + e.getMessage());
        }
        return false;
    }

    /**
     * Gets total revenue for an event.
     */
    public double getEventRevenue(int eventId) {
        String sql = """
                SELECT SUM(total_price) as total
                FROM event_booking
                WHERE event_id = ? AND booking_status = 'CONFIRMED'
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble("total");
            }
        } catch (SQLException e) {
            System.err.println("[EventBookingService] getEventRevenue: " + e.getMessage());
        }
        return 0.0;
    }

    /**
     * Gets total tickets sold for an event.
     */
    public int getTotalTicketsSold(int eventId) {
        String sql = """
                SELECT SUM(ticket_quantity) as total
                FROM event_booking
                WHERE event_id = ? AND booking_status = 'CONFIRMED'
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("total");
            }
        } catch (SQLException e) {
            System.err.println("[EventBookingService] getTotalTicketsSold: " + e.getMessage());
        }
        return 0;
    }

    // ── Mapping ──────────────────────────────────────────────────────────────
    private EventBooking mapEventBooking(ResultSet rs) throws SQLException {
        return new EventBooking(
                rs.getInt("id"),
                rs.getInt("event_id"),
                rs.getInt("user_id"),
                rs.getString("booking_status"),
                rs.getInt("ticket_quantity"),
                rs.getDouble("total_price"),
                rs.getString("ticket_type"),
                rs.getDate("booking_date").toLocalDate(),
                rs.getString("booking_reference"),
                rs.getTimestamp("created_at").toLocalDateTime(),
                rs.getTimestamp("updated_at").toLocalDateTime()
        );
    }
}

