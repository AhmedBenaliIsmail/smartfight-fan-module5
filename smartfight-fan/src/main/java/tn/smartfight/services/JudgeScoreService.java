package tn.smartfight.services;

import tn.smartfight.database.DBConnection;
import tn.smartfight.models.JudgeScore;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JudgeScoreService {

    private final Connection conn;

    public JudgeScoreService() {
        this.conn = DBConnection.getInstance();
    }

    /**
     * Returns all judge scores for a given fight result.
     */
    public List<JudgeScore> getScoresByFightResult(int fightResultId) {
        List<JudgeScore> list = new ArrayList<>();
        String sql = """
                SELECT id, fight_result_id, judge_name, score_red, score_blue
                FROM judge_score
                WHERE fight_result_id = ?
                ORDER BY id ASC
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, fightResultId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapJudgeScore(rs));
            }
        } catch (SQLException e) {
            System.err.println("[JudgeScoreService] getScoresByFightResult: " + e.getMessage());
        }
        return list;
    }

    /**
     * Returns scores from a specific judge.
     */
    public List<JudgeScore> getScoresByJudge(String judgeName) {
        List<JudgeScore> list = new ArrayList<>();
        String sql = """
                SELECT id, fight_result_id, judge_name, score_red, score_blue
                FROM judge_score
                WHERE judge_name = ?
                ORDER BY fight_result_id DESC
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, judgeName);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapJudgeScore(rs));
            }
        } catch (SQLException e) {
            System.err.println("[JudgeScoreService] getScoresByJudge: " + e.getMessage());
        }
        return list;
    }

    /**
     * Creates new judge score.
     */
    public int createJudgeScore(JudgeScore score) {
        String sql = """
                INSERT INTO judge_score (fight_result_id, judge_name, score_red, score_blue)
                VALUES (?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, score.getFightResultId());
            ps.setString(2, score.getJudgeName());
            ps.setInt(3, score.getScoreRed());
            ps.setInt(4, score.getScoreBlue());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("[JudgeScoreService] createJudgeScore: " + e.getMessage());
        }
        return -1;
    }

    /**
     * Updates existing judge score.
     */
    public boolean updateJudgeScore(JudgeScore score) {
        String sql = """
                UPDATE judge_score
                SET score_red = ?, score_blue = ?
                WHERE id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, score.getScoreRed());
            ps.setInt(2, score.getScoreBlue());
            ps.setInt(3, score.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[JudgeScoreService] updateJudgeScore: " + e.getMessage());
        }
        return false;
    }

    /**
     * Calculates the majority decision from multiple judges.
     */
    public String calculateMajorityDecision(int fightResultId) {
        List<JudgeScore> scores = getScoresByFightResult(fightResultId);
        if (scores.isEmpty()) return "UNKNOWN";

        int redCount = 0, blueCount = 0, drawCount = 0;
        for (JudgeScore score : scores) {
            String decision = score.getDecision();
            if ("RED".equals(decision)) redCount++;
            else if ("BLUE".equals(decision)) blueCount++;
            else drawCount++;
        }

        if (redCount > blueCount) return "RED";
        if (blueCount > redCount) return "BLUE";
        return "DRAW";
    }

    /**
     * Gets average scores for red and blue corners.
     */
    public double[] getAverageScores(int fightResultId) {
        double[] avg = {0.0, 0.0};
        List<JudgeScore> scores = getScoresByFightResult(fightResultId);
        if (scores.isEmpty()) return avg;

        double redSum = 0, blueSum = 0;
        for (JudgeScore score : scores) {
            redSum += score.getScoreRed();
            blueSum += score.getScoreBlue();
        }
        avg[0] = redSum / scores.size();
        avg[1] = blueSum / scores.size();
        return avg;
    }

    // ── Mapping ──────────────────────────────────────────────────────────────
    private JudgeScore mapJudgeScore(ResultSet rs) throws SQLException {
        return new JudgeScore(
                rs.getInt("id"),
                rs.getInt("fight_result_id"),
                rs.getString("judge_name"),
                rs.getInt("score_red"),
                rs.getInt("score_blue")
        );
    }
}

