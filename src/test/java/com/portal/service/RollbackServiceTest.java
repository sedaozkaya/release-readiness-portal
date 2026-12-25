package com.portal.service;

import com.portal.domain.ReleaseCandidate;
import com.portal.domain.ReleaseStatus;
import com.portal.exception.InvalidStateTransitionException;
import com.portal.exception.ReleaseNotFoundException;
import com.portal.repository.ProjectMembershipRepository;
import com.portal.repository.ReleaseCandidateRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RollbackServiceTest {

    @Mock
    private ReleaseCandidateRepository releaseRepository;

    @Mock
    private ProjectMembershipRepository membershipRepository;

    private DeploymentService deploymentService;

    @BeforeEach
    void setUp() {
        deploymentService = new DeploymentService(releaseRepository, membershipRepository);
    }

    @Test
    void rollbackDeployedReleaseWithReasonSucceeds() {
        UUID releaseId = UUID.randomUUID();
        ReleaseCandidate release = new ReleaseCandidate(
                releaseId, "payments-app", "v2.3.0", "dev-01", false, ReleaseStatus.DEPLOYED);
        when(releaseRepository.findById(releaseId)).thenReturn(Optional.of(release));
        when(releaseRepository.save(any(ReleaseCandidate.class))).thenAnswer(inv -> inv.getArgument(0));

        ReleaseCandidate result = deploymentService.rollbackRelease(releaseId, "ops-01", "Critical 500 errors in checkout");

        assertThat(result.getStatus()).isEqualTo(ReleaseStatus.ROLLED_BACK);
        verify(releaseRepository).save(release);
    }

    @Test
    void rollbackWithBlankReasonIsRejected() {
        UUID releaseId = UUID.randomUUID();

        assertThatThrownBy(() -> deploymentService.rollbackRelease(releaseId, "ops-01", "   "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("reason");
    }

    @Test
    void rollbackWithNullReasonIsRejected() {
        UUID releaseId = UUID.randomUUID();

        assertThatThrownBy(() -> deploymentService.rollbackRelease(releaseId, "ops-01", null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("reason");
    }

    @Test
    void rollbackNonDeployedReleaseThrowsInvalidStateTransition() {
        UUID releaseId = UUID.randomUUID();
        ReleaseCandidate release = new ReleaseCandidate(
                releaseId, "payments-app", "v2.4.0", "dev-01", false, ReleaseStatus.APPROVED);
        when(releaseRepository.findById(releaseId)).thenReturn(Optional.of(release));

        assertThatThrownBy(() -> deploymentService.rollbackRelease(releaseId, "ops-01", "Need rollback"))
                .isInstanceOf(InvalidStateTransitionException.class);
    }

    @Test
    void rollbackAlreadyRolledBackReleaseThrowsInvalidStateTransition() {
        UUID releaseId = UUID.randomUUID();
        ReleaseCandidate release = new ReleaseCandidate(
                releaseId, "payments-app", "v2.5.0", "dev-01", false, ReleaseStatus.ROLLED_BACK);
        when(releaseRepository.findById(releaseId)).thenReturn(Optional.of(release));

        assertThatThrownBy(() -> deploymentService.rollbackRelease(releaseId, "ops-01", "Second attempt"))
                .isInstanceOf(InvalidStateTransitionException.class);
    }

    @Test
    void rollbackMissingReleaseThrowsNotFound() {
        UUID releaseId = UUID.randomUUID();
        when(releaseRepository.findById(releaseId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> deploymentService.rollbackRelease(releaseId, "ops-01", "Reason"))
                .isInstanceOf(ReleaseNotFoundException.class);
    }
}
