package com.portal.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "approval_records")
public class ApprovalRecord {

    @Id
    private UUID id;

    @Column(name = "release_id", nullable = false)
    private UUID releaseId;

    @Column(name = "approver_id", nullable = false)
    private String approverId;

    @Column
    private String comment;

    @Column(name = "approved_at", nullable = false)
    private Instant approvedAt;

    protected ApprovalRecord() {
    }

    public ApprovalRecord(UUID releaseId, String approverId, String comment, Instant approvedAt) {
        this.id = UUID.randomUUID();
        this.releaseId = releaseId;
        this.approverId = approverId;
        this.comment = comment;
        this.approvedAt = approvedAt;
    }

    public UUID getId() {
        return id;
    }

    public UUID getReleaseId() {
        return releaseId;
    }

    public String getApproverId() {
        return approverId;
    }

    public String getComment() {
        return comment;
    }

    public Instant getApprovedAt() {
        return approvedAt;
    }
}
