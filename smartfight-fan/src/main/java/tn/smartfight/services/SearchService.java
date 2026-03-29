package tn.smartfight.services;

import tn.smartfight.database.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SearchService {

    private final Connection conn;

    public SearchService() {
        this.conn = DBConnection.getInstance();
    }

    /**
     * Searches for fighters by name.
     */
    public List<java.util.Map<String, Object>> searchFighters(String query) {
        List<java.util.Map<String, Object>> results = new ArrayList<>();
        String sql = """
                SELECT f.id, CONCAT(u.first_name, ' ', u.last_name) as name, 
                       f.nickname, wc.name as weight_class, f.wins, f.losses
                FROM fighter f
                JOIN user u ON f.user_id = u.id
                LEFT JOIN weight_class wc ON f.weight_class_id = wc.id
                WHERE u.first_name LIKE ? OR u.last_name LIKE ? OR f.nickname LIKE ?
                LIMIT 20
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            String pattern = "%" + query + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    java.util.Map<String, Object> result = new java.util.HashMap<>();
                    result.put("id", rs.getInt("id"));
                    result.put("name", rs.getString("name"));
                    result.put("nickname", rs.getString("nickname"));
                    result.put("weight_class", rs.getString("weight_class"));
                    result.put("record", rs.getInt("wins") + "-" + rs.getInt("losses"));
                    results.add(result);
                }
            }
        } catch (SQLException e) {
            System.err.println("[SearchService] searchFighters: " + e.getMessage());
        }
        return results;
    }

    /**
     * Searches for events by name.
     */
    public List<java.util.Map<String, Object>> searchEvents(String query) {
        List<java.util.Map<String, Object>> results = new ArrayList<>();
        String sql = """
                SELECT e.id, e.name, e.start_date, e.status, 
                       d.name as discipline, v.name as venue
                FROM event e
                LEFT JOIN discipline d ON e.discipline_id = d.id
                LEFT JOIN venue v ON e.venue_id = v.id
                WHERE e.name LIKE ? AND e.status != 'CANCELLED'
                LIMIT 20
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + query + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    java.util.Map<String, Object> result = new java.util.HashMap<>();
                    result.put("id", rs.getInt("id"));
                    result.put("name", rs.getString("name"));
                    result.put("date", rs.getDate("start_date"));
                    result.put("status", rs.getString("status"));
                    result.put("discipline", rs.getString("discipline"));
                    result.put("venue", rs.getString("venue"));
                    results.add(result);
                }
            }
        } catch (SQLException e) {
            System.err.println("[SearchService] searchEvents: " + e.getMessage());
        }
        return results;
    }

    /**
     * Searches for blog articles.
     */
    public List<java.util.Map<String, Object>> searchBlogArticles(String query) {
        List<java.util.Map<String, Object>> results = new ArrayList<>();
        String sql = """
                SELECT id, title, summary, created_at, view_count
                FROM blog_article
                WHERE status = 'PUBLISHED' AND (title LIKE ? OR content LIKE ?)
                ORDER BY view_count DESC
                LIMIT 20
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            String pattern = "%" + query + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    java.util.Map<String, Object> result = new java.util.HashMap<>();
                    result.put("id", rs.getInt("id"));
                    result.put("title", rs.getString("title"));
                    result.put("summary", rs.getString("summary"));
                    result.put("date", rs.getDate("created_at"));
                    result.put("views", rs.getInt("view_count"));
                    results.add(result);
                }
            }
        } catch (SQLException e) {
            System.err.println("[SearchService] searchBlogArticles: " + e.getMessage());
        }
        return results;
    }

    /**
     * Global search across fighters, events, and articles.
     */
    public java.util.Map<String, List<java.util.Map<String, Object>>> globalSearch(String query) {
        java.util.Map<String, List<java.util.Map<String, Object>>> results = new java.util.HashMap<>();
        results.put("fighters", searchFighters(query));
        results.put("events", searchEvents(query));
        results.put("articles", searchBlogArticles(query));
        return results;
    }
}

