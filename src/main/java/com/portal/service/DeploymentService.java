package com.portal.service;

import com.portal.domain.ReleaseCandidate;
import com.portal.domain.ReleaseStatus;
import com.portal.exception.ReleaseNotFoundException;
import com.portal.repository.ReleaseCandidateRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class DeploymentService {

    private final ReleaseCandidateRepository releaseRepository;

    public DeploymentService(ReleaseCandidateRepository releaseRepository) {
        this.releaseRepository = releaseRepository;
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
