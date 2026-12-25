package com.portal.dto;

import com.portal.domain.ReleaseStatus;

import java.util.UUID;

public record RollbackResponse(UUID releaseId, ReleaseStatus status, String rolledBackBy, String reason) {
}
