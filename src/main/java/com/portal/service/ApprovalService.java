package com.portal.service;

import com.portal.domain.ApprovalRecord;
import com.portal.domain.ChecklistItem;
import com.portal.domain.ProjectMembership;
import com.portal.domain.ProjectRole;
import com.portal.domain.ReleaseCandidate;
import com.portal.domain.ReleaseStatus;
import com.portal.exception.InvalidStateTransitionException;
import com.portal.exception.ReleaseNotFoundException;
import com.portal.exception.UnauthorizedApprovalException;
import com.portal.repository.ApprovalRecordRepository;
import com.portal.repository.ChecklistItemRepository;
import com.portal.repository.ProjectMembershipRepository;
import com.portal.repository.ReleaseCandidateRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class ApprovalService {

    private final ReleaseCandidateRepository releaseRepository;
    private final ProjectMembershipRepository membershipRepository;
    private final ApprovalRecordRepository approvalRecordRepository;
    private final ChecklistItemRepository checklistItemRepository;
    private final ChecklistService checklistService;

    @Autowired
    public ApprovalService(
            ReleaseCandidateRepository releaseRepository,
            ProjectMembershipRepository membershipRepository,
            ApprovalRecordRepository approvalRecordRepository,
            ChecklistItemRepository checklistItemRepository,
            ChecklistService checklistService) {
        this.releaseRepository = releaseRepository;
        this.membershipRepository = membershipRepository;
        this.approvalRecordRepository = approvalRecordRepository;
        this.checklistItemRepository = checklistItemRepository;
        this.checklistService = checklistService;
    }

    ApprovalService() {
        this(null, null, null, null, null);
    }

    @Transactional
    public ApprovalRecord approveById(UUID releaseId, String approverId, String comment) {
        ReleaseCandidate release = releaseRepository.findById(releaseId)
                .orElseThrow(() -> new ReleaseNotFoundException("Release candidate not found: " + releaseId));
        List<ProjectMembership> memberships = membershipRepository.findByProjectId(release.getProjectId());

        validateApproverEligibility(release, approverId, memberships);
        ReleaseStatus targetStatus = resolveTargetStatus(release, approverId);
        if (!release.getStatus().canTransitionTo(targetStatus)) {
            throw new InvalidStateTransitionException(release.getStatus(), targetStatus);
        }
        List<ChecklistItem> checklistItems = checklistItemRepository.findByReleaseId(releaseId);
        checklistService.validateAllPassed(checklistItems);

        applyApprovalTransition(release, approverId, targetStatus);
        ApprovalRecord record = new ApprovalRecord(release.getId(), approverId, comment, Instant.now());
        releaseRepository.save(release);
        return approvalRecordRepository.save(record);
    }

    public ApprovalRecord approve(
            ReleaseCandidate release,
            String approverId,
            List<ProjectMembership> memberships,
            String comment) {
        validateApproverEligibility(release, approverId, memberships);
        ReleaseStatus targetStatus = resolveTargetStatus(release, approverId);
        applyApprovalTransition(release, approverId, targetStatus);
        return new ApprovalRecord(release.getId(), approverId, comment, Instant.now());
    }

    private ReleaseStatus resolveTargetStatus(ReleaseCandidate release, String approverId) {
        if (release.isDataMigration() && release.getStatus() == ReleaseStatus.READY) {
            return ReleaseStatus.PENDING_SECOND_APPROVAL;
        }
        if (release.getStatus() == ReleaseStatus.PENDING_SECOND_APPROVAL
                && approverId.equals(release.getFirstApproverId())) {
            throw new UnauthorizedApprovalException(
                    "Approver '" + approverId + "' cannot provide both first and second approvals."
            );
        }
        return ReleaseStatus.APPROVED;
    }

    private void applyApprovalTransition(
            ReleaseCandidate release,
            String approverId,
            ReleaseStatus targetStatus) {
        release.transitionTo(targetStatus);
        if (targetStatus == ReleaseStatus.PENDING_SECOND_APPROVAL) {
            release.setFirstApproverId(approverId);
        }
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
