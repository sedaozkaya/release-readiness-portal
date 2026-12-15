package com.portal.dto;

import com.portal.domain.ReleaseStatus;

import java.time.Instant;
import java.util.UUID;

public record ApprovalResponse(
        UUID releaseId,
        ReleaseStatus status,
        UUID approvalRecordId,
        String approverId,
        Instant approvedAt
) {
}
