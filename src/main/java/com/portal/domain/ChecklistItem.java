package com.portal.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "checklist_items")
public class ChecklistItem {

    @Id
    private UUID id;

    @Column(name = "release_id", nullable = false)
    private UUID releaseId;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ChecklistStatus status;

    @Column(nullable = false)
    private boolean required;

    protected ChecklistItem() {
    }

    public ChecklistItem(String name, ChecklistStatus status, boolean required) {
        this(UUID.randomUUID(), name, status, required);
    }

    public ChecklistItem(UUID releaseId, String name, ChecklistStatus status, boolean required) {
        this.id = UUID.randomUUID();
        this.releaseId = releaseId;
        this.name = name;
        this.status = status;
        this.required = required;
    }

    public UUID getId() {
        return id;
    }

    public UUID getReleaseId() {
        return releaseId;
    }

    public String getName() {
        return name;
    }

    public ChecklistStatus getStatus() {
        return status;
    }

    public boolean isRequired() {
        return required;
    }
}
