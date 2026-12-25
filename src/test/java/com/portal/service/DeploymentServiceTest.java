package com.portal.service;

import com.portal.domain.ProjectMembership;
import com.portal.domain.ProjectRole;
import com.portal.domain.ReleaseCandidate;
import com.portal.domain.ReleaseStatus;
import com.portal.exception.InvalidStateTransitionException;
import com.portal.exception.ReleaseNotFoundException;
import com.portal.exception.UnauthorizedDeploymentException;
import com.portal.repository.ProjectMembershipRepository;
import com.portal.repository.ReleaseCandidateRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.portal.repository.RollbackRecordRepository;


/** REQ-04 / SR-05: only an OPERATIONS member of the project may deploy, and only an APPROVED release. */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class DeploymentServiceTest {

    @Mock
    private ReleaseCandidateRepository releaseRepository;

    @Mock
    private ProjectMembershipRepository membershipRepository;

    @Mock
    private RollbackRecordRepository rollbackRecordRepository;

    private DeploymentService deploymentService;

    @BeforeEach
    void setUp() {
        deploymentService = new DeploymentService(
            releaseRepository, membershipRepository, rollbackRecordRepository);
        when(membershipRepository.findByProjectId("payments-app")).thenReturn(List.of(
                new ProjectMembership("payments-app", "dev-01", ProjectRole.DEVELOPER),
                new ProjectMembership("payments-app", "lead-01", ProjectRole.APPROVER),
                new ProjectMembership("payments-app", "ops-01", ProjectRole.OPERATIONS),
                new ProjectMembership("mobile-app", "ops-02", ProjectRole.OPERATIONS)
        ));
        when(releaseRepository.save(any(ReleaseCandidate.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private ReleaseCandidate givenRelease(ReleaseStatus status) {
        ReleaseCandidate release = new ReleaseCandidate(
                UUID.randomUUID(), "payments-app", "v2.4.0", "dev-01", false, status);
        when(releaseRepository.findById(release.getId())).thenReturn(Optional.of(release));
        return release;
    }

    @Test
    void operationsMemberDeploysApprovedRelease() {
        ReleaseCandidate release = givenRelease(ReleaseStatus.APPROVED);

        ReleaseCandidate result = deploymentService.deployRelease(release.getId(), "ops-01");

        assertThat(result.getStatus()).isEqualTo(ReleaseStatus.DEPLOYED);
        verify(releaseRepository).save(release);
    }

    @ParameterizedTest
    @EnumSource(value = ReleaseStatus.class, names = "APPROVED", mode = EnumSource.Mode.EXCLUDE)
    void deployIsRejectedWhenReleaseIsNotApproved(ReleaseStatus status) {
        ReleaseCandidate release = givenRelease(status);

        assertThatThrownBy(() -> deploymentService.deployRelease(release.getId(), "ops-01"))
                .isInstanceOf(InvalidStateTransitionException.class);

        assertThat(release.getStatus()).isEqualTo(status);
        verify(releaseRepository, never()).save(any());
    }

    @ParameterizedTest
    @ValueSource(strings = {"dev-01", "lead-01", "ops-02", "stranger"})
    @NullAndEmptySource
    void deployIsRejectedWhenActorIsNotOperationsOfTheProject(String actorId) {
        ReleaseCandidate release = givenRelease(ReleaseStatus.APPROVED);

        assertThatThrownBy(() -> deploymentService.deployRelease(release.getId(), actorId))
                .isInstanceOf(UnauthorizedDeploymentException.class);

        assertThat(release.getStatus()).isEqualTo(ReleaseStatus.APPROVED);
        verify(releaseRepository, never()).save(any());
    }

    @Test
    void deployOfMissingReleaseThrowsNotFound() {
        UUID missingId = UUID.randomUUID();
        when(releaseRepository.findById(missingId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> deploymentService.deployRelease(missingId, "ops-01"))
                .isInstanceOf(ReleaseNotFoundException.class);
    }
}
