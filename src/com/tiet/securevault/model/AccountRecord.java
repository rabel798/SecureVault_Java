package com.tiet.securevault.model;

import java.io.Serializable;

/**
 * Domain entity representing an encrypted credential record.
 * 
 * UCS553: Enterprise Web Application Mini Project
 * Thapar Institute of Engineering & Technology, Patiala
 * Team: Rahul Singh (1024170067), Krrish Dhaneja (1024170080), Rhythmpreet Singh (1024170301)
 */
public class AccountRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String serviceName;
    private String username;
    private String password;
    private String url;
    private String category;
    private String notes;
    private boolean favorite;
    private long createdAt;
    private long lastModifiedAt;

    public AccountRecord() {
        this.createdAt = System.currentTimeMillis();
        this.lastModifiedAt = this.createdAt;
        this.category = "Personal";
        this.favorite = false;
        this.url = "";
        this.notes = "";
    }

    public AccountRecord(String id, String serviceName, String username, String password, String url, String category, String notes, boolean favorite) {
        this.id = id;
        this.serviceName = serviceName;
        this.username = username;
        this.password = password;
        this.url = url != null ? url : "";
        this.category = category != null ? category : "Personal";
        this.notes = notes != null ? notes : "";
        this.favorite = favorite;
        this.createdAt = System.currentTimeMillis();
        this.lastModifiedAt = this.createdAt;
    }

    public AccountRecord(AccountRecord source) {
        this(source.id, source.serviceName, source.username, source.password, source.url,
                source.category, source.notes, source.favorite);
        this.createdAt = source.createdAt;
        this.lastModifiedAt = source.lastModifiedAt;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getServiceName() { return serviceName; }
    public void setServiceName(String serviceName) { this.serviceName = serviceName; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public boolean isFavorite() { return favorite; }
    public void setFavorite(boolean favorite) { this.favorite = favorite; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public long getLastModifiedAt() { return lastModifiedAt; }
    public void setLastModifiedAt(long lastModifiedAt) { this.lastModifiedAt = lastModifiedAt; }
}
