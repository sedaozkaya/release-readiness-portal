package com.portal.service;

import com.portal.domain.ApprovalRecord;
import com.portal.domain.ProjectMembership;
import com.portal.domain.ReleaseCandidate;
import com.portal.domain.ReleaseStatus;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class ApprovalService {

    public ApprovalRecord approve(
            ReleaseCandidate release,
            String approverId,
            List<ProjectMembership> memberships,
            String comment) {
        // Intentional permissive stub for TDD-2 RED phase (REQ-02 / SR-03):
        // approves without enforcing author separation or project approver eligibility
        release.setStatus(ReleaseStatus.APPROVED);
        return new ApprovalRecord(release.getId(), approverId, comment, Instant.now());
    }
}
