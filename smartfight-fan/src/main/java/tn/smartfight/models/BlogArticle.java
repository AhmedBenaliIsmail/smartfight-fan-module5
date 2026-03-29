package tn.smartfight.models;

import java.time.LocalDateTime;

public class BlogArticle {
    private int id;
    private int categoryId;
    private int authorId;
    private String title;
    private String content;
    private String summary;
    private String imageUrl;
    private String status;              // PUBLISHED | DRAFT | ARCHIVED
    private int viewCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public BlogArticle() {}

    public BlogArticle(int id, int categoryId, int authorId, String title, String content, 
                      String summary, String imageUrl, String status, int viewCount,
                      LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.categoryId = categoryId;
        this.authorId = authorId;
        this.title = title;
        this.content = content;
        this.summary = summary;
        this.imageUrl = imageUrl;
        this.status = status;
        this.viewCount = viewCount;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // ── Getters ──────────────────────────────────────────────────────────────
    public int getId()                 { return id; }
    public int getCategoryId()         { return categoryId; }
    public int getAuthorId()           { return authorId; }
    public String getTitle()           { return title; }
    public String getContent()         { return content; }
    public String getSummary()         { return summary; }
    public String getImageUrl()        { return imageUrl; }
    public String getStatus()          { return status; }
    public int getViewCount()          { return viewCount; }
    public LocalDateTime getCreatedAt(){ return createdAt; }
    public LocalDateTime getUpdatedAt(){ return updatedAt; }

    // ── Setters ──────────────────────────────────────────────────────────────
    public void setId(int id)                                { this.id = id; }
    public void setCategoryId(int categoryId)                { this.categoryId = categoryId; }
    public void setAuthorId(int authorId)                    { this.authorId = authorId; }
    public void setTitle(String title)                       { this.title = title; }
    public void setContent(String content)                   { this.content = content; }
    public void setSummary(String summary)                   { this.summary = summary; }
    public void setImageUrl(String imageUrl)                { this.imageUrl = imageUrl; }
    public void setStatus(String status)                     { this.status = status; }
    public void setViewCount(int viewCount)                  { this.viewCount = viewCount; }
    public void setCreatedAt(LocalDateTime createdAt)        { this.createdAt = createdAt; }
    public void setUpdatedAt(LocalDateTime updatedAt)        { this.updatedAt = updatedAt; }

    // ── Helper Methods ───────────────────────────────────────────────────────
    public boolean isPublished() { return "PUBLISHED".equals(status); }
    public boolean isDraft() { return "DRAFT".equals(status); }

    @Override
    public String toString() {
        return String.format("[%s] %s (Views: %d)", status, title, viewCount);
    }
}

