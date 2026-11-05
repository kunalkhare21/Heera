package com.heera.issue;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(
    name = "issues",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_issues_project_number",
            columnNames = {"project_id", "issue_number"}
        )
    },
    indexes = {
        @Index(
            name = "idx_issues_project_status",
            columnList = "project_id, status"
        ),
        @Index(
            name = "idx_issues_assignee",
            columnList = "assignee_id"
        )
    }
)
public class Issue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "project_id", nullable = false)
    private Long projectId;

    @Column(name = "issue_number", nullable = false)
    private Long issueNumber;

    @Column(nullable = false, length = 255)
    private String summary;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "issue_type", nullable = false, length = 20)
    private String issueType = "TASK";

    @Column(nullable = false, length = 20)
    private String status = "OPEN";

    @Column(nullable = false, length = 20)
    private String priority = "MEDIUM";

    @Column(name = "reporter_id", nullable = false)
    private Long reporterId;

    @Column(name = "assignee_id")
    private Long assigneeId;

    @Column(
        name = "created_at",
        nullable = false,
        insertable = false,
        updatable = false
    )
    private Instant createdAt;

    @Column(
        name = "updated_at",
        nullable = false,
        insertable = false,
        updatable = false
    )
    private Instant updatedAt;

    protected Issue() {
    }

    public Issue(
            Long projectId,
            Long issueNumber,
            String summary,
            String description,
            String issueType,
            String status,
            String priority,
            Long reporterId,
            Long assigneeId) {
        this.projectId = projectId;
        this.issueNumber = issueNumber;
        this.summary = summary;
        this.description = description;
        this.issueType = issueType;
        this.status = status;
        this.priority = priority;
        this.reporterId = reporterId;
        this.assigneeId = assigneeId;
    }

    public void updateDetails(
            String summary,
            String description,
            String issueType,
            String priority,
            Long assigneeId) {

        this.summary = summary;
        this.description = description;
        this.issueType = issueType;
        this.priority = priority;
        this.assigneeId = assigneeId;
    }

    public void changeStatus(String status) {
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public Long getProjectId() {
        return projectId;
    }

    public Long getIssueNumber() {
        return issueNumber;
    }

    public String getIssueKey() {
        return issueNumber == null ? null : issueNumber.toString();
    }

    public String getSummary() {
        return summary;
    }

    public String getDescription() {
        return description;
    }

    public String getIssueType() {
        return issueType;
    }

    public String getStatus() {
        return status;
    }

    public String getPriority() {
        return priority;
    }

    public Long getReporterId() {
        return reporterId;
    }

    public Long getAssigneeId() {
        return assigneeId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
