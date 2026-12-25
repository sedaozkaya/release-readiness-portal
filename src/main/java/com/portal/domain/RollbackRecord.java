package com.portal.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "rollback_records")
public class RollbackRecord {

    @Id
    private UUID id;

    @Column(name = "release_id", nullable = false)
    private UUID releaseId;

    @Column(name = "actor_id", nullable = false)
    private String actorId;

    @Column(nullable = false, length = 500)
    private String reason;

    @Column(name = "rolled_back_at", nullable = false)
    private Instant rolledBackAt;

    protected RollbackRecord() {
    }

    public RollbackRecord(UUID releaseId, String actorId, String reason, Instant rolledBackAt) {
        this.id = UUID.randomUUID();
        this.releaseId = releaseId;
        this.actorId = actorId;
        this.reason = reason;
        this.rolledBackAt = rolledBackAt != null ? rolledBackAt : Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getReleaseId() {
        return releaseId;
    }

    public String getActorId() {
        return actorId;
    }

    public String getReason() {
        return reason;
    }

    public Instant getRolledBackAt() {
        return rolledBackAt;
    }
}
