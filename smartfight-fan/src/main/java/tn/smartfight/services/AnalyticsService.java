package tn.smartfight.services;

import tn.smartfight.database.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AnalyticsService {

    private final Connection conn;

    public AnalyticsService() {
        this.conn = DBConnection.getInstance();
    }

    /**
     * Gets total number of active fighters.
     */
    public int getTotalActiveFighters() {
        String sql = "SELECT COUNT(*) as total FROM fighter WHERE status = 'ACTIVE'";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt("total");
        } catch (SQLException e) {
            System.err.println("[AnalyticsService] getTotalActiveFighters: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Gets total number of events.
     */
    public int getTotalEvents() {
        String sql = "SELECT COUNT(*) as total FROM event";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt("total");
        } catch (SQLException e) {
            System.err.println("[AnalyticsService] getTotalEvents: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Gets total number of fights completed.
     */
    public int getTotalFights() {
        String sql = "SELECT COUNT(*) as total FROM fight_result";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt("total");
        } catch (SQLException e) {
            System.err.println("[AnalyticsService] getTotalFights: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Gets fighter statistics by discipline.
     */
    public List<java.util.Map<String, Object>> getFightersByDiscipline() {
        List<java.util.Map<String, Object>> stats = new ArrayList<>();
        String sql = """
                SELECT d.name, COUNT(f.id) as fighter_count
                FROM discipline d
                LEFT JOIN ranking r ON d.id = r.discipline_id
                LEFT JOIN fighter f ON r.fighter_id = f.id
                GROUP BY d.id, d.name
                ORDER BY fighter_count DESC
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                java.util.Map<String, Object> stat = new java.util.HashMap<>();
                stat.put("discipline", rs.getString("name"));
                stat.put("count", rs.getInt("fighter_count"));
                stats.add(stat);
            }
        } catch (SQLException e) {
            System.err.println("[AnalyticsService] getFightersByDiscipline: " + e.getMessage());
        }
        return stats;
    }

    /**
     * Gets events by status.
     */
    public java.util.Map<String, Integer> getEventsByStatus() {
        java.util.Map<String, Integer> stats = new java.util.HashMap<>();
        String sql = """
                SELECT status, COUNT(*) as count
                FROM event
                GROUP BY status
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                stats.put(rs.getString("status"), rs.getInt("count"));
            }
        } catch (SQLException e) {
            System.err.println("[AnalyticsService] getEventsByStatus: " + e.getMessage());
        }
        return stats;
    }

    /**
     * Gets average performance score.
     */
    public double getAveragePerformanceScore() {
        String sql = "SELECT AVG(score) as avg_score FROM performance_score";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getDouble("avg_score");
        } catch (SQLException e) {
            System.err.println("[AnalyticsService] getAveragePerformanceScore: " + e.getMessage());
        }
        return 0.0;
    }

    /**
     * Gets top 10 fighters by ranking points.
     */
    public List<java.util.Map<String, Object>> getTopFighters(int limit) {
        List<java.util.Map<String, Object>> topFighters = new ArrayList<>();
        String sql = """
                SELECT r.id, r.rank_position, CONCAT(u.first_name, ' ', u.last_name) as fighter_name,
                       r.points, d.name as discipline
                FROM ranking r
                JOIN fighter f ON r.fighter_id = f.id
                JOIN user u ON f.user_id = u.id
                LEFT JOIN discipline d ON r.discipline_id = d.id
                ORDER BY r.points DESC
                LIMIT ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    java.util.Map<String, Object> fighter = new java.util.HashMap<>();
                    fighter.put("rank", rs.getInt("rank_position"));
                    fighter.put("name", rs.getString("fighter_name"));
                    fighter.put("points", rs.getDouble("points"));
                    fighter.put("discipline", rs.getString("discipline"));
                    topFighters.add(fighter);
                }
            }
        } catch (SQLException e) {
            System.err.println("[AnalyticsService] getTopFighters: " + e.getMessage());
        }
        return topFighters;
    }

    /**
     * Gets fight results summary.
     */
    public java.util.Map<String, Integer> getFightResultsSummary() {
        java.util.Map<String, Integer> summary = new java.util.HashMap<>();
        String sql = """
                SELECT method AS result_type, COUNT(*) as count
                FROM fight_result
                GROUP BY method
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                summary.put(rs.getString("result_type"), rs.getInt("count"));
            }
        } catch (SQLException e) {
            System.err.println("[AnalyticsService] getFightResultsSummary: " + e.getMessage());
        }
        return summary;
    }
}

