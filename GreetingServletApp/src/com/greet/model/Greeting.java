package com.greet.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Domain model representing a greeting card.
 *
 * <p>Maps to the {@code greetings} table. {@code createdByName} is not a
 * persisted column &mdash; it is populated by a JOIN against the {@code users}
 * table so the dashboard can display the author's username.</p>
 */
public class Greeting implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private String message;
    private String imagePath;        // relative web path, e.g. "/uploads/uuid.jpg"
    private Integer createdById;      // FK to users.id; Integer so it can be null
    private String createdByName;     // populated via JOIN, not a table column
    private LocalDateTime createdAt;

    public Greeting() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public Integer getCreatedById() {
        return createdById;
    }

    public void setCreatedById(Integer createdById) {
        this.createdById = createdById;
    }

    public String getCreatedByName() {
        return createdByName;
    }

    public void setCreatedByName(String createdByName) {
        this.createdByName = createdByName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Greeting{id=" + id + ", message='" + message + "'}";
    }
}
