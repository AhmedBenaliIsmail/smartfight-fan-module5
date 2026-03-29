package tn.smartfight.models;

import java.time.LocalDateTime;

public class BlogCategory {
    private int id;
    private String name;
    private String description;
    private String slug;
    private String imageUrl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public BlogCategory() {}

    public BlogCategory(int id, String name, String description, String slug, 
                       String imageUrl, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.slug = slug;
        this.imageUrl = imageUrl;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // ── Getters ──────────────────────────────────────────────────────────────
    public int getId()                 { return id; }
    public String getName()            { return name; }
    public String getDescription()     { return description; }
    public String getSlug()            { return slug; }
    public String getImageUrl()        { return imageUrl; }
    public LocalDateTime getCreatedAt(){ return createdAt; }
    public LocalDateTime getUpdatedAt(){ return updatedAt; }

    // ── Setters ──────────────────────────────────────────────────────────────
    public void setId(int id)                                { this.id = id; }
    public void setName(String name)                         { this.name = name; }
    public void setDescription(String description)           { this.description = description; }
    public void setSlug(String slug)                         { this.slug = slug; }
    public void setImageUrl(String imageUrl)                { this.imageUrl = imageUrl; }
    public void setCreatedAt(LocalDateTime createdAt)        { this.createdAt = createdAt; }
    public void setUpdatedAt(LocalDateTime updatedAt)        { this.updatedAt = updatedAt; }

    @Override
    public String toString() {
        return name;
    }
}

