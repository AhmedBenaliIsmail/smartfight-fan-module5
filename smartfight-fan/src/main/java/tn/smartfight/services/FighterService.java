package tn.smartfight.services;

import tn.smartfight.database.DBConnection;
import tn.smartfight.models.Fighter;
import tn.smartfight.models.PerformanceScore;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FighterService {

    private final Connection conn;

    public FighterService() {
        this.conn = DBConnection.getInstance();
    }

    /**
     * Returns all ACTIVE fighters with their user name and weight class.
     */
    public List<Fighter> getAllActiveFighters() {
        List<Fighter> list = new ArrayList<>();
        String sql = """
                SELECT f.id, u.first_name, u.last_name, f.nickname,
                       f.date_of_birth, f.nationality,
                       wc.name AS weight_class,
                       f.wins, f.losses, f.draws, f.status
                FROM fighter f
                JOIN user u         ON f.user_id         = u.id
                LEFT JOIN weight_class wc ON f.weight_class_id = wc.id
                WHERE f.status = 'ACTIVE'
                ORDER BY u.last_name, u.first_name
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapFighter(rs));
        } catch (SQLException e) {
            System.err.println("[FighterService] getAllActiveFighters: " + e.getMessage());
        }
        return list;
    }

    /**
     * Returns fighters registered in a specific event.
     */
    public List<Fighter> getFightersByEvent(int eventId) {
        List<Fighter> list = new ArrayList<>();
        String sql = """
                SELECT f.id, u.first_name, u.last_name, f.nickname,
                       f.date_of_birth, f.nationality,
                       wc.name AS weight_class,
                       f.wins, f.losses, f.draws, f.status
                FROM event_fighter ef
                JOIN fighter f       ON ef.fighter_id      = f.id
                JOIN user u          ON f.user_id          = u.id
                LEFT JOIN weight_class wc ON f.weight_class_id = wc.id
                WHERE ef.event_id = ?
                ORDER BY ef.corner
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapFighter(rs));
            }
        } catch (SQLException e) {
            System.err.println("[FighterService] getFightersByEvent: " + e.getMessage());
        }
        return list;
    }

    /**
     * Returns a single fighter by their id.
     */
    public Fighter getFighterById(int id) {
        String sql = """
                SELECT f.id, u.first_name, u.last_name, f.nickname,
                       f.date_of_birth, f.nationality,
                       wc.name AS weight_class,
                       f.wins, f.losses, f.draws, f.status
                FROM fighter f
                JOIN user u         ON f.user_id         = u.id
                LEFT JOIN weight_class wc ON f.weight_class_id = wc.id
                WHERE f.id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapFighter(rs);
            }
        } catch (SQLException e) {
            System.err.println("[FighterService] getFighterById: " + e.getMessage());
        }
        return null;
    }

    /**
     * Returns the latest performance score for a fighter.
     * Returns a zeroed object if none found.
     */
    public PerformanceScore getPerformanceScore(int fighterId) {
        String sql = """
                SELECT id, fighter_id, score, aggression, defense, technique, experience
                FROM performance_score
                WHERE fighter_id = ?
                ORDER BY calculated_at DESC
                LIMIT 1
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, fighterId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    PerformanceScore p = new PerformanceScore();
                    p.setId(rs.getInt("id"));
                    p.setFighterId(rs.getInt("fighter_id"));
                    p.setScore(rs.getDouble("score"));
                    p.setAggression(rs.getDouble("aggression"));
                    p.setDefense(rs.getDouble("defense"));
                    p.setTechnique(rs.getDouble("technique"));
                    p.setExperience(rs.getDouble("experience"));
                    return p;
                }
            }
        } catch (SQLException e) {
            System.err.println("[FighterService] getPerformanceScore: " + e.getMessage());
        }
        return new PerformanceScore(fighterId, 0, 0, 0, 0, 0);
    }

    // ── Helper ───────────────────────────────────────────────────────────────

    private Fighter mapFighter(ResultSet rs) throws SQLException {
        Fighter f = new Fighter();
        f.setId(rs.getInt("id"));
        f.setFirstName(rs.getString("first_name"));
        f.setLastName(rs.getString("last_name"));
        f.setNickname(rs.getString("nickname"));
        Date dob = rs.getDate("date_of_birth");
        f.setDateOfBirth(dob != null ? dob.toLocalDate() : null);
        f.setNationality(rs.getString("nationality"));
        f.setWeightClass(rs.getString("weight_class"));
        f.setWins(rs.getInt("wins"));
        f.setLosses(rs.getInt("losses"));
        f.setDraws(rs.getInt("draws"));
        f.setStatus(rs.getString("status"));
        return f;
    }
}
