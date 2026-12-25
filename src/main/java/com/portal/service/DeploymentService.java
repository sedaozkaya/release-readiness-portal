package com.portal.service;

import com.portal.domain.ProjectRole;
import com.portal.domain.ReleaseCandidate;
import com.portal.domain.ReleaseStatus;
import com.portal.exception.ReleaseNotFoundException;
import com.portal.exception.UnauthorizedDeploymentException;
import com.portal.repository.ProjectMembershipRepository;
import com.portal.repository.ReleaseCandidateRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class DeploymentService {

    private final ReleaseCandidateRepository releaseRepository;
    private final ProjectMembershipRepository membershipRepository;

    public DeploymentService(
            ReleaseCandidateRepository releaseRepository,
            ProjectMembershipRepository membershipRepository) {
        this.releaseRepository = releaseRepository;
        this.membershipRepository = membershipRepository;
    }

    @Transactional
    public ReleaseCandidate deployRelease(UUID releaseId, String actorId) {
        ReleaseCandidate release = releaseRepository.findById(releaseId)
                .orElseThrow(() -> new ReleaseNotFoundException("Release candidate not found: " + releaseId));

        boolean isOperations = actorId != null && membershipRepository.findByProjectId(release.getProjectId()).stream()
                .anyMatch(m -> release.getProjectId().equals(m.getProjectId())
                        && actorId.equals(m.getUserId())
                        && m.getRole() == ProjectRole.OPERATIONS);
        if (!isOperations) {
            throw new UnauthorizedDeploymentException(
                    "User '" + actorId + "' does not hold OPERATIONS role for project '" + release.getProjectId() + "'.");
        }

        release.transitionTo(ReleaseStatus.DEPLOYED);
        return releaseRepository.save(release);
    }

    @Transactional
    public ReleaseCandidate rollbackRelease(UUID releaseId, String actorId, String reason) {
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("Rollback reason must not be blank");
        }

        ReleaseCandidate release = releaseRepository.findById(releaseId)
                .orElseThrow(() -> new ReleaseNotFoundException("Release candidate not found: " + releaseId));

        release.transitionTo(ReleaseStatus.ROLLED_BACK);
        return releaseRepository.save(release);
    }
}
