package com.portal.dto;

import com.portal.domain.ReleaseStatus;

import java.util.UUID;

public record DeploymentResponse(UUID releaseId, ReleaseStatus status, String deployedBy) {
}
