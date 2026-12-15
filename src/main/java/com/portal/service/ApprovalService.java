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
        validateApproverEligibility(release, approverId, memberships);
        release.setStatus(ReleaseStatus.APPROVED);
        return new ApprovalRecord(release.getId(), approverId, comment, Instant.now());
    }

    private void validateApproverEligibility(
            ReleaseCandidate release,
            String approverId,
            List<ProjectMembership> memberships) {
        if (approverId == null || approverId.isBlank()) {
            throw new UnauthorizedApprovalException("Approver identity is required.");
        }
        if (approverId.equals(release.getAuthorId())) {
            throw new UnauthorizedApprovalException(
                    "Author '" + approverId + "' cannot self-approve their own release candidate."
            );
        }
        if (!hasApproverRoleForProject(release.getProjectId(), approverId, memberships)) {
            throw new UnauthorizedApprovalException(
                    "User '" + approverId + "' does not hold APPROVER role for project '" + release.getProjectId() + "'."
            );
        }
    }

    private boolean hasApproverRoleForProject(
            String projectId,
            String userId,
            List<ProjectMembership> memberships) {
        if (memberships == null) {
            return false;
        }
        return memberships.stream()
                .anyMatch(m -> projectId.equals(m.getProjectId())
                        && userId.equals(m.getUserId())
                        && m.getRole() == ProjectRole.APPROVER);
    }
}
