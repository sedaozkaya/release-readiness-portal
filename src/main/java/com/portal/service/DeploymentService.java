package com.portal.service;

import com.portal.domain.ProjectRole;
import com.portal.domain.ReleaseCandidate;
import com.portal.domain.ReleaseStatus;
import com.portal.domain.RollbackRecord;
import com.portal.exception.ReleaseNotFoundException;
import com.portal.exception.UnauthorizedDeploymentException;
import com.portal.repository.ProjectMembershipRepository;
import com.portal.repository.ReleaseCandidateRepository;
import com.portal.repository.RollbackRecordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class DeploymentService {

    private final ReleaseCandidateRepository releaseRepository;
    private final ProjectMembershipRepository membershipRepository;
    private final RollbackRecordRepository rollbackRecordRepository;

    public DeploymentService(
            ReleaseCandidateRepository releaseRepository,
            ProjectMembershipRepository membershipRepository,
            RollbackRecordRepository rollbackRecordRepository) {
        this.releaseRepository = releaseRepository;
        this.membershipRepository = membershipRepository;
        this.rollbackRecordRepository = rollbackRecordRepository;
    }

    @Transactional
    public ReleaseCandidate deployRelease(UUID releaseId, String actorId) {
        ReleaseCandidate release = releaseRepository.findById(releaseId)
                .orElseThrow(() -> new ReleaseNotFoundException("Release candidate not found: " + releaseId));

        requireOperationsRole(release.getProjectId(), actorId);

        release.transitionTo(ReleaseStatus.DEPLOYED);
        return releaseRepository.save(release);
    }

    @Transactional
    public ReleaseCandidate rollbackRelease(UUID releaseId, String actorId, String reason) {
        ReleaseCandidate release = releaseRepository.findById(releaseId)
                .orElseThrow(() -> new ReleaseNotFoundException("Release candidate not found: " + releaseId));

        requireOperationsRole(release.getProjectId(), actorId);

        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("Rollback reason must not be blank");
        }
        String trimmedReason = reason.trim();
        if (trimmedReason.length() > 500) {
            throw new IllegalArgumentException("Rollback reason must not exceed 500 characters");
        }


        release.transitionTo(ReleaseStatus.ROLLED_BACK);
        ReleaseCandidate saved = releaseRepository.save(release);
        rollbackRecordRepository.save(new RollbackRecord(release.getId(), actorId, trimmedReason, Instant.now()));
        return saved;
    }

    private void requireOperationsRole(String projectId, String actorId) {
        boolean isOperations = actorId != null && membershipRepository.findByProjectId(projectId).stream()
                .anyMatch(m -> projectId.equals(m.getProjectId())
                        && actorId.equals(m.getUserId())
                        && m.getRole() == ProjectRole.OPERATIONS);
        if (!isOperations) {
            throw new UnauthorizedDeploymentException(
                    "User '" + actorId + "' does not hold OPERATIONS role for project '" + projectId + "'.");
        }
    }
}
