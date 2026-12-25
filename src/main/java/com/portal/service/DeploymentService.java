package com.portal.service;

import com.portal.domain.ReleaseCandidate;
import com.portal.domain.ReleaseStatus;
import com.portal.exception.ReleaseNotFoundException;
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
        throw new UnsupportedOperationException("REQ-04 not implemented yet");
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
