package com.tesspitch.pos_rental_system.model;

import java.time.LocalDateTime;

public class ReportSummary {
    private Long id;
    private String type; // CUSTOMER or ORDER
    private String related; // e.g., product SKU or order #
    private String reporter;
    private String message;
    private LocalDateTime createdAt;

    public ReportSummary() {}

    public ReportSummary(Long id, String type, String related, String reporter, String message, LocalDateTime createdAt) {
        this.id = id;
        this.type = type;
        this.related = related;
        this.reporter = reporter;
        this.message = message;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getRelated() { return related; }
    public void setRelated(String related) { this.related = related; }
    public String getReporter() { return reporter; }
    public void setReporter(String reporter) { this.reporter = reporter; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
