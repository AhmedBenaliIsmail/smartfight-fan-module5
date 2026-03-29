package tn.smartfight.services;

import tn.smartfight.database.DBConnection;
import tn.smartfight.models.FightStatistic;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FightStatService {

    private final Connection conn;

    public FightStatService() {
        this.conn = DBConnection.getInstance();
    }

    /**
     * Returns all statistics for a given fight result.
     */
    public List<FightStatistic> getStatsByFightResult(int fightResultId) {
        List<FightStatistic> list = new ArrayList<>();
        String sql = """
                SELECT id, fight_result_id, fighter_id, strikes_landed, strikes_thrown,
                       takedowns, submissions, knockdowns
                FROM fight_statistic
                WHERE fight_result_id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, fightResultId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapFightStatistic(rs));
            }
        } catch (SQLException e) {
            System.err.println("[FightStatService] getStatsByFightResult: " + e.getMessage());
        }
        return list;
    }

    /**
     * Returns statistics for a specific fighter in a given fight.
     */
    public FightStatistic getStatsByFighterAndFight(int fightResultId, int fighterId) {
        String sql = """
                SELECT id, fight_result_id, fighter_id, strikes_landed, strikes_thrown,
                       takedowns, submissions, knockdowns
                FROM fight_statistic
                WHERE fight_result_id = ? AND fighter_id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, fightResultId);
            ps.setInt(2, fighterId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapFightStatistic(rs);
            }
        } catch (SQLException e) {
            System.err.println("[FightStatService] getStatsByFighterAndFight: " + e.getMessage());
        }
        return null;
    }

    /**
     * Returns statistics for a fighter across all their fights.
     */
    public List<FightStatistic> getStatsByFighter(int fighterId) {
        List<FightStatistic> list = new ArrayList<>();
        String sql = """
                SELECT id, fight_result_id, fighter_id, strikes_landed, strikes_thrown,
                       takedowns, submissions, knockdowns
                FROM fight_statistic
                WHERE fighter_id = ?
                ORDER BY fight_result_id DESC
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, fighterId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapFightStatistic(rs));
            }
        } catch (SQLException e) {
            System.err.println("[FightStatService] getStatsByFighter: " + e.getMessage());
        }
        return list;
    }

    /**
     * Creates new fight statistics.
     */
    public int createFightStatistic(FightStatistic stat) {
        String sql = """
                INSERT INTO fight_statistic 
                (fight_result_id, fighter_id, strikes_landed, strikes_thrown, takedowns, submissions, knockdowns)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, stat.getFightResultId());
            ps.setInt(2, stat.getFighterId());
            ps.setInt(3, stat.getStrikesLanded());
            ps.setInt(4, stat.getStrikesThrown());
            ps.setInt(5, stat.getTakedowns());
            ps.setInt(6, stat.getSubmissions());
            ps.setInt(7, stat.getKnockdowns());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("[FightStatService] createFightStatistic: " + e.getMessage());
        }
        return -1;
    }

    /**
     * Updates existing fight statistics.
     */
    public boolean updateFightStatistic(FightStatistic stat) {
        String sql = """
                UPDATE fight_statistic
                SET strikes_landed = ?, strikes_thrown = ?, takedowns = ?, submissions = ?, knockdowns = ?
                WHERE id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, stat.getStrikesLanded());
            ps.setInt(2, stat.getStrikesThrown());
            ps.setInt(3, stat.getTakedowns());
            ps.setInt(4, stat.getSubmissions());
            ps.setInt(5, stat.getKnockdowns());
            ps.setInt(6, stat.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[FightStatService] updateFightStatistic: " + e.getMessage());
        }
        return false;
    }

    /**
     * Calculate average strike accuracy for a fighter.
     */
    public double getAverageStrikeAccuracy(int fighterId) {
        String sql = """
                SELECT AVG((strikes_landed * 100.0) / NULLIF(strikes_thrown, 0)) as avg_accuracy
                FROM fight_statistic
                WHERE fighter_id = ? AND strikes_thrown > 0
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, fighterId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble("avg_accuracy");
            }
        } catch (SQLException e) {
            System.err.println("[FightStatService] getAverageStrikeAccuracy: " + e.getMessage());
        }
        return 0.0;
    }

    // ── Mapping ──────────────────────────────────────────────────────────────
    private FightStatistic mapFightStatistic(ResultSet rs) throws SQLException {
        return new FightStatistic(
                rs.getInt("id"),
                rs.getInt("fight_result_id"),
                rs.getInt("fighter_id"),
                rs.getInt("strikes_landed"),
                rs.getInt("strikes_thrown"),
                rs.getInt("takedowns"),
                rs.getInt("submissions"),
                rs.getInt("knockdowns")
        );
    }
}

