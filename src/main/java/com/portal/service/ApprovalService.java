package com.portal.service;

import com.portal.domain.ApprovalRecord;
import com.portal.domain.ProjectMembership;
import com.portal.domain.ProjectRole;
import com.portal.domain.ReleaseCandidate;
import com.portal.domain.ReleaseStatus;
import com.portal.exception.UnauthorizedApprovalException;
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
        if (approverId == null || approverId.isBlank()) {
            throw new UnauthorizedApprovalException("Approver identity is required.");
        }
        if (approverId.equals(release.getAuthorId())) {
            throw new UnauthorizedApprovalException(
                    "Author '" + approverId + "' cannot self-approve their own release candidate."
            );
        }

        boolean isEligibleProjectApprover = memberships != null && memberships.stream()
                .anyMatch(m -> release.getProjectId().equals(m.getProjectId())
                        && approverId.equals(m.getUserId())
                        && m.getRole() == ProjectRole.APPROVER);

        if (!isEligibleProjectApprover) {
            throw new UnauthorizedApprovalException(
                    "User '" + approverId + "' does not hold APPROVER role for project '" + release.getProjectId() + "'."
            );
        }

        release.setStatus(ReleaseStatus.APPROVED);
        return new ApprovalRecord(release.getId(), approverId, comment, Instant.now());
    }
}
