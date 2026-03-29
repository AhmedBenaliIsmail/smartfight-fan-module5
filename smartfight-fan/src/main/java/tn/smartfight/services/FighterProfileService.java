package tn.smartfight.services;

import tn.smartfight.database.DBConnection;
import tn.smartfight.models.Fighter;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FighterProfileService {

    private final Connection conn;

    public FighterProfileService() {
        this.conn = DBConnection.getInstance();
    }

    /**
     * Returns complete profile data for a fighter including statistics.
     */
    public java.util.Map<String, Object> getFighterCompleteProfile(int fighterId) {
        java.util.Map<String, Object> profile = new java.util.HashMap<>();
        
        // Get basic fighter data
        Fighter fighter = getFighterData(fighterId);
        if (fighter == null) return profile;
        
        profile.put("fighter", fighter);
        profile.put("career_stats", getCareerStatistics(fighterId, fighter));
        
        // Get performance score
        String perfSql = """
                SELECT score, aggression, defense, technique, experience
                FROM performance_score
                WHERE fighter_id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(perfSql)) {
            ps.setInt(1, fighterId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    profile.put("performance_score", rs.getDouble("score"));
                    profile.put("aggression", rs.getDouble("aggression"));
                    profile.put("defense", rs.getDouble("defense"));
                    profile.put("technique", rs.getDouble("technique"));
                    profile.put("experience", rs.getDouble("experience"));
                }
            }
        } catch (SQLException e) {
            System.err.println("[FighterProfileService] Performance Score: " + e.getMessage());
        }

        // Get ranking
        String rankSql = """
                SELECT rank_position, points, season
                FROM ranking
                WHERE fighter_id = ?
                LIMIT 1
                """;
        try (PreparedStatement ps = conn.prepareStatement(rankSql)) {
            ps.setInt(1, fighterId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    profile.put("rank_position", rs.getInt("rank_position"));
                    profile.put("rank_points", rs.getDouble("points"));
                    profile.put("season", rs.getString("season"));
                }
            }
        } catch (SQLException e) {
            System.err.println("[FighterProfileService] Ranking: " + e.getMessage());
        }

        return profile;
    }

    /**
     * Aggregates career statistics from official record + logged fight/stat tables.
     */
    public java.util.Map<String, Object> getCareerStatistics(int fighterId, Fighter fighter) {
        java.util.Map<String, Object> stats = new java.util.HashMap<>();

        int wins = fighter != null ? fighter.getWins() : 0;
        int losses = fighter != null ? fighter.getLosses() : 0;
        int draws = fighter != null ? fighter.getDraws() : 0;
        int officialTotalFights = wins + losses + draws;

        stats.put("wins", wins);
        stats.put("losses", losses);
        stats.put("draws", draws);
        stats.put("official_total_fights", officialTotalFights);

        String fightAggSql = """
                SELECT COUNT(*) AS logged_total_fights,
                       COALESCE(SUM(CASE WHEN winner_id = ? THEN 1 ELSE 0 END), 0) AS logged_wins,
                       COALESCE(SUM(CASE WHEN winner_id = ? AND method IN ('KO','TKO','SUBMISSION') THEN 1 ELSE 0 END), 0) AS logged_finish_wins,
                       COALESCE(SUM(CASE WHEN winner_id = ? AND method = 'DECISION' THEN 1 ELSE 0 END), 0) AS decision_wins
                FROM fight_result
                WHERE fighter_red_id = ? OR fighter_blue_id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(fightAggSql)) {
            ps.setInt(1, fighterId);
            ps.setInt(2, fighterId);
            ps.setInt(3, fighterId);
            ps.setInt(4, fighterId);
            ps.setInt(5, fighterId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int loggedTotalFights = rs.getInt("logged_total_fights");
                    int loggedWins = rs.getInt("logged_wins");
                    int loggedFinishWins = rs.getInt("logged_finish_wins");
                    int decisionWins = rs.getInt("decision_wins");

                    // Use one source consistently: logged wins when available, otherwise official-record fallback.
                    int finishWins;
                    if (loggedWins > 0) {
                        finishWins = Math.min(Math.max(0, loggedFinishWins), loggedWins);
                    } else {
                        int fallbackFinishWins = Math.max(0, wins - decisionWins);
                        finishWins = Math.min(fallbackFinishWins, wins);
                    }

                    stats.put("logged_total_fights", loggedTotalFights);
                    stats.put("logged_wins", loggedWins);
                    stats.put("finish_wins", finishWins);
                    stats.put("decision_wins", decisionWins);
                }
            }
        } catch (SQLException e) {
            System.err.println("[FighterProfileService] getCareerStatistics(fights): " + e.getMessage());
        }

        String statAggSql = """
                SELECT COALESCE(SUM(strikes_landed), 0) AS total_strikes_landed,
                       COALESCE(SUM(strikes_thrown), 0) AS total_strikes_thrown,
                       COALESCE(SUM(takedowns), 0) AS total_takedowns
                FROM fight_statistic
                WHERE fighter_id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(statAggSql)) {
            ps.setInt(1, fighterId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int landed = rs.getInt("total_strikes_landed");
                    int thrown = rs.getInt("total_strikes_thrown");
                    int takedowns = rs.getInt("total_takedowns");
                    stats.put("total_strikes_landed", landed);
                    stats.put("total_strikes_thrown", thrown);
                    stats.put("total_takedowns", takedowns);
                }
            }
        } catch (SQLException e) {
            System.err.println("[FighterProfileService] getCareerStatistics(stats): " + e.getMessage());
        }

        int finishWins = ((Number) stats.getOrDefault("finish_wins", 0)).intValue();
        int loggedWins = ((Number) stats.getOrDefault("logged_wins", 0)).intValue();
        int winsForRate = ((Number) stats.getOrDefault("wins", 0)).intValue();
        int landed = ((Number) stats.getOrDefault("total_strikes_landed", 0)).intValue();
        int thrown = ((Number) stats.getOrDefault("total_strikes_thrown", 0)).intValue();

        double winRate = officialTotalFights > 0 ? (winsForRate * 100.0) / officialTotalFights : 0.0;
        int finishRateDenominator = loggedWins > 0 ? loggedWins : winsForRate;
        finishWins = Math.min(Math.max(0, finishWins), Math.max(0, finishRateDenominator));
        double finishRate = finishRateDenominator > 0 ? (finishWins * 100.0) / finishRateDenominator : 0.0;
        double strikeAccuracy = thrown > 0 ? (landed * 100.0) / thrown : 0.0;

        stats.put("win_rate", winRate);
        stats.put("finish_rate", finishRate);
        stats.put("strike_accuracy", strikeAccuracy);

        return stats;
    }

    /**
     * Gets basic fighter data.
     */
    private Fighter getFighterData(int fighterId) {
        String sql = """
                SELECT f.id, u.first_name, u.last_name, f.nickname,
                       f.date_of_birth, f.nationality, f.photo_url,
                       wc.name AS weight_class,
                       f.wins, f.losses, f.draws, f.status
                FROM fighter f
                JOIN user u ON f.user_id = u.id
                LEFT JOIN weight_class wc ON f.weight_class_id = wc.id
                WHERE f.id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, fighterId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapFighter(rs);
            }
        } catch (SQLException e) {
            System.err.println("[FighterProfileService] getFighterData: " + e.getMessage());
        }
        return null;
    }

    /**
     * Gets fighter's recent matches (last 5).
     */
    public List<java.util.Map<String, Object>> getRecentMatches(int fighterId) {
        List<java.util.Map<String, Object>> matches = new ArrayList<>();
        String sql = """
                SELECT fr.id, fr.winner_id, fr.method AS result_type, fr.fight_date,
                       (CASE WHEN fr.fighter_red_id = ? THEN f2.id ELSE f1.id END) as opponent_id,
                       (CASE WHEN fr.fighter_red_id = ? THEN CONCAT(u2.first_name, ' ', u2.last_name)
                              ELSE CONCAT(u1.first_name, ' ', u1.last_name) END) as opponent_name
                FROM fight_result fr
                JOIN fighter f1 ON fr.fighter_red_id = f1.id
                JOIN fighter f2 ON fr.fighter_blue_id = f2.id
                JOIN user u1 ON f1.user_id = u1.id
                JOIN user u2 ON f2.user_id = u2.id
                WHERE fr.fighter_red_id = ? OR fr.fighter_blue_id = ?
                ORDER BY fr.fight_date DESC
                LIMIT 5
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, fighterId);
            ps.setInt(2, fighterId);
            ps.setInt(3, fighterId);
            ps.setInt(4, fighterId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    java.util.Map<String, Object> match = new java.util.HashMap<>();
                    match.put("match_id", rs.getInt("id"));
                    match.put("opponent_id", rs.getInt("opponent_id"));
                    match.put("opponent_name", rs.getString("opponent_name"));
                    match.put("result", rs.getString("result_type"));
                    match.put("winner_id", rs.getInt("winner_id"));
                    match.put("date", rs.getDate("fight_date"));
                    matches.add(match);
                }
            }
        } catch (SQLException e) {
            System.err.println("[FighterProfileService] getRecentMatches: " + e.getMessage());
        }
        return matches;
    }

    /**
     * Updates fighter profile information.
     */
    public boolean updateFighterInfo(Fighter fighter) {
        String nickname = normalizeNullable(fighter.getNickname());
        String nationality = normalizeNullable(fighter.getNationality());
        String photoUrl = normalizeNullable(fighter.getPhotoUrl());
        String status = normalizeStatus(fighter.getStatus());

        String sql = """
                UPDATE fighter
                SET nickname = ?, nationality = ?, photo_url = ?, status = ?
                WHERE id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nickname);
            ps.setString(2, nationality);
            ps.setString(3, photoUrl);
            ps.setString(4, status);
            ps.setInt(5, fighter.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[FighterProfileService] updateFighterInfo: " + e.getMessage());
        }
        return false;
    }

    private String normalizeNullable(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private String normalizeStatus(String status) {
        String normalized = status == null ? "ACTIVE" : status.trim().toUpperCase();
        if (!"ACTIVE".equals(normalized) && !"INACTIVE".equals(normalized) && !"SUSPENDED".equals(normalized)) {
            return "ACTIVE";
        }
        return normalized;
    }

    // ── Mapping ──────────────────────────────────────────────────────────────
    private Fighter mapFighter(ResultSet rs) throws SQLException {
        return new Fighter(
                rs.getInt("id"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("nickname"),
                rs.getDate("date_of_birth") != null ? rs.getDate("date_of_birth").toLocalDate() : null,
                rs.getString("nationality"),
                rs.getString("photo_url"),
                rs.getString("weight_class"),
                rs.getInt("wins"),
                rs.getInt("losses"),
                rs.getInt("draws"),
                rs.getString("status")
        );
    }
}
