package com.portal.domain;

import com.portal.exception.InvalidStateTransitionException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "release_candidates")
public class ReleaseCandidate {

    @Id
    private UUID id;

    @Column(name = "project_id", nullable = false)
    private String projectId;

    @Column(nullable = false)
    private String version;

    @Column(name = "author_id", nullable = false)
    private String authorId;

    @Column(name = "data_migration", nullable = false)
    private boolean dataMigration;

    @Column(name = "first_approver_id")
    private String firstApproverId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReleaseStatus status;

    protected ReleaseCandidate() {
    }

    public ReleaseCandidate(
            UUID id,
            String projectId,
            String version,
            String authorId,
            boolean dataMigration,
            ReleaseStatus status) {
        this.id = id != null ? id : UUID.randomUUID();
        this.projectId = projectId;
        this.version = version;
        this.authorId = authorId;
        this.dataMigration = dataMigration;
        this.status = status;
    }

    public UUID getId() {
        return id;
    }

    public String getProjectId() {
        return projectId;
    }

    public String getVersion() {
        return version;
    }

    public String getAuthorId() {
        return authorId;
    }

    public boolean isDataMigration() {
        return dataMigration;
    }

    public ReleaseStatus getStatus() {
        return status;
    }
    
    public String getFirstApproverId() {
        return firstApproverId;
    }

    public void setFirstApproverId(String firstApproverId) {
        this.firstApproverId = firstApproverId;
    }

    public void transitionTo(ReleaseStatus target) {
        if (!status.canTransitionTo(target)) {
            throw new InvalidStateTransitionException(status, target);
        }
        this.status = target;
    }
}
