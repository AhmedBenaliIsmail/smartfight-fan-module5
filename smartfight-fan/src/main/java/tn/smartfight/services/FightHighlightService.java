package tn.smartfight.services;

import tn.smartfight.database.DBConnection;
import tn.smartfight.models.FightHighlight;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class FightHighlightService {

    private final Connection conn;

    public FightHighlightService() {
        this.conn = DBConnection.getInstance();
        ensureTable();
    }

    public FightHighlight getByFightResultId(int fightResultId) {
        String sql = """
                SELECT fight_result_id, video_local_path, video_url, normalized_source
                FROM fight_highlight
                WHERE fight_result_id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, fightResultId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    FightHighlight highlight = new FightHighlight();
                    highlight.setFightResultId(rs.getInt("fight_result_id"));
                    highlight.setVideoLocalPath(rs.getString("video_local_path"));
                    highlight.setVideoUrl(rs.getString("video_url"));
                    highlight.setNormalizedSource(rs.getString("normalized_source"));
                    return highlight;
                }
            }
        } catch (SQLException e) {
            System.err.println("[FightHighlightService] getByFightResultId: " + e.getMessage());
        }
        return null;
    }

    public boolean upsertHighlight(int fightResultId, String videoLocalPath, String videoUrl) {
        String normalizedLocal = normalizeLocalPath(videoLocalPath);
        String normalizedUrl = normalizeUrl(videoUrl);
        String normalizedSource = normalizedUrl != null ? normalizedUrl : normalizedLocal;

        // One video per fight requires at least one source (URL or local path).
        if (normalizedSource == null) {
            return false;
        }

        String sql = """
                INSERT INTO fight_highlight (fight_result_id, video_local_path, video_url, normalized_source)
                VALUES (?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    video_local_path = VALUES(video_local_path),
                    video_url = VALUES(video_url),
                    normalized_source = VALUES(normalized_source)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, fightResultId);
            ps.setString(2, normalizedLocal);
            ps.setString(3, normalizedUrl);
            ps.setString(4, normalizedSource);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[FightHighlightService] upsertHighlight: " + e.getMessage());
            return false;
        }
    }

    private void ensureTable() {
        String sql = """
                CREATE TABLE IF NOT EXISTS fight_highlight (
                    id INT PRIMARY KEY AUTO_INCREMENT,
                    fight_result_id INT NOT NULL UNIQUE,
                    video_local_path VARCHAR(512),
                    video_url VARCHAR(512),
                    normalized_source VARCHAR(512),
                    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
                )
                """;
        try (Statement st = conn.createStatement()) {
            st.execute(sql);
        } catch (SQLException e) {
            System.err.println("[FightHighlightService] ensureTable: " + e.getMessage());
        }
    }

    private String normalizeLocalPath(String value) {
        String normalized = normalizeText(value);
        if (normalized == null) {
            return null;
        }
        try {
            return Path.of(normalized).toAbsolutePath().normalize().toString();
        } catch (Exception e) {
            return normalized;
        }
    }

    private String normalizeUrl(String value) {
        String normalized = normalizeText(value);
        if (normalized == null) {
            return null;
        }
        String lower = normalized.toLowerCase();
        if (!lower.startsWith("http://") && !lower.startsWith("https://")) {
            return null;
        }
        return normalized;
    }

    private String normalizeText(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}

