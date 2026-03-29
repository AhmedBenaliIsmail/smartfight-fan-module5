package tn.smartfight.services;

import tn.smartfight.database.DBConnection;
import tn.smartfight.models.BlogArticle;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class BlogService {

    private final Connection conn;

    public BlogService() {
        this.conn = DBConnection.getInstance();
    }

    /**
     * Returns all published blog articles, newest first.
     */
    public List<BlogArticle> getPublishedArticles() {
        List<BlogArticle> list = new ArrayList<>();
        String sql = """
                SELECT id, category_id, author_id, title, content, summary, image_url,
                       status, view_count, created_at, updated_at
                FROM blog_article
                WHERE status = 'PUBLISHED'
                ORDER BY created_at DESC
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapBlogArticle(rs));
        } catch (SQLException e) {
            System.err.println("[BlogService] getPublishedArticles: " + e.getMessage());
        }
        return list;
    }

    /**
     * Returns articles by category.
     */
    public List<BlogArticle> getArticlesByCategory(int categoryId) {
        List<BlogArticle> list = new ArrayList<>();
        String sql = """
                SELECT id, category_id, author_id, title, content, summary, image_url,
                       status, view_count, created_at, updated_at
                FROM blog_article
                WHERE category_id = ? AND status = 'PUBLISHED'
                ORDER BY created_at DESC
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapBlogArticle(rs));
            }
        } catch (SQLException e) {
            System.err.println("[BlogService] getArticlesByCategory: " + e.getMessage());
        }
        return list;
    }

    /**
     * Returns single article by ID.
     */
    public BlogArticle getArticleById(int id) {
        String sql = """
                SELECT id, category_id, author_id, title, content, summary, image_url,
                       status, view_count, created_at, updated_at
                FROM blog_article
                WHERE id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapBlogArticle(rs);
            }
        } catch (SQLException e) {
            System.err.println("[BlogService] getArticleById: " + e.getMessage());
        }
        return null;
    }

    /**
     * Creates new blog article.
     */
    public int createArticle(BlogArticle article) {
        String sql = """
                INSERT INTO blog_article (category_id, author_id, title, content, summary, image_url, status, view_count, created_at, updated_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, article.getCategoryId());
            ps.setInt(2, article.getAuthorId());
            ps.setString(3, article.getTitle());
            ps.setString(4, article.getContent());
            ps.setString(5, article.getSummary());
            ps.setString(6, article.getImageUrl());
            ps.setString(7, article.getStatus());
            ps.setInt(8, article.getViewCount());
            ps.setTimestamp(9, Timestamp.valueOf(LocalDateTime.now()));
            ps.setTimestamp(10, Timestamp.valueOf(LocalDateTime.now()));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("[BlogService] createArticle: " + e.getMessage());
        }
        return -1;
    }

    /**
     * Updates blog article.
     */
    public boolean updateArticle(BlogArticle article) {
        String sql = """
                UPDATE blog_article
                SET title = ?, content = ?, summary = ?, image_url = ?, status = ?, updated_at = ?
                WHERE id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, article.getTitle());
            ps.setString(2, article.getContent());
            ps.setString(3, article.getSummary());
            ps.setString(4, article.getImageUrl());
            ps.setString(5, article.getStatus());
            ps.setTimestamp(6, Timestamp.valueOf(LocalDateTime.now()));
            ps.setInt(7, article.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[BlogService] updateArticle: " + e.getMessage());
        }
        return false;
    }

    /**
     * Increments view count for article.
     */
    public void incrementViewCount(int articleId) {
        String sql = "UPDATE blog_article SET view_count = view_count + 1 WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, articleId);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("[BlogService] incrementViewCount: " + e.getMessage());
        }
    }

    // ── Mapping ──────────────────────────────────────────────────────────────
    private BlogArticle mapBlogArticle(ResultSet rs) throws SQLException {
        return new BlogArticle(
                rs.getInt("id"),
                rs.getInt("category_id"),
                rs.getInt("author_id"),
                rs.getString("title"),
                rs.getString("content"),
                rs.getString("summary"),
                rs.getString("image_url"),
                rs.getString("status"),
                rs.getInt("view_count"),
                rs.getTimestamp("created_at").toLocalDateTime(),
                rs.getTimestamp("updated_at").toLocalDateTime()
        );
    }
}

