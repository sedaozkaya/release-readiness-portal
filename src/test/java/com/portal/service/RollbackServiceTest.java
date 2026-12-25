package com.portal.service;

import com.portal.domain.ProjectMembership;
import com.portal.domain.ProjectRole;
import com.portal.domain.ReleaseCandidate;
import com.portal.domain.ReleaseStatus;
import com.portal.domain.RollbackRecord;
import com.portal.exception.InvalidStateTransitionException;
import com.portal.exception.ReleaseNotFoundException;
import com.portal.exception.UnauthorizedDeploymentException;
import com.portal.repository.ProjectMembershipRepository;
import com.portal.repository.ReleaseCandidateRepository;
import com.portal.repository.RollbackRecordRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RollbackServiceTest {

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
    }

    private void stubOperationsMember(String projectId, String userId) {
        when(membershipRepository.findByProjectId(projectId))
                .thenReturn(List.of(new ProjectMembership(projectId, userId, ProjectRole.OPERATIONS)));
    }

    @Test
    void rollbackDeployedReleaseWithReasonSucceedsAndSavesRecord() {
        UUID releaseId = UUID.randomUUID();
        ReleaseCandidate release = new ReleaseCandidate(
                releaseId, "payments-app", "v2.3.0", "dev-01", false, ReleaseStatus.DEPLOYED);
        when(releaseRepository.findById(releaseId)).thenReturn(Optional.of(release));
        stubOperationsMember("payments-app", "ops-01");
        when(releaseRepository.save(any(ReleaseCandidate.class))).thenAnswer(inv -> inv.getArgument(0));

        ReleaseCandidate result = deploymentService.rollbackRelease(
                releaseId, "ops-01", "Critical 500 errors in checkout");

        assertThat(result.getStatus()).isEqualTo(ReleaseStatus.ROLLED_BACK);
        verify(releaseRepository).save(release);

        ArgumentCaptor<RollbackRecord> recordCaptor = ArgumentCaptor.forClass(RollbackRecord.class);
        verify(rollbackRecordRepository).save(recordCaptor.capture());
        RollbackRecord savedRecord = recordCaptor.getValue();
        assertThat(savedRecord.getReleaseId()).isEqualTo(releaseId);
        assertThat(savedRecord.getActorId()).isEqualTo("ops-01");
        assertThat(savedRecord.getReason()).isEqualTo("Critical 500 errors in checkout");
        assertThat(savedRecord.getRolledBackAt()).isNotNull();
    }

    @Test
    void rollbackByNonOperationsMemberIsForbidden() {
        UUID releaseId = UUID.randomUUID();
        ReleaseCandidate release = new ReleaseCandidate(
                releaseId, "payments-app", "v2.3.0", "dev-01", false, ReleaseStatus.DEPLOYED);
        when(releaseRepository.findById(releaseId)).thenReturn(Optional.of(release));
        when(membershipRepository.findByProjectId("payments-app"))
                .thenReturn(List.of(new ProjectMembership("payments-app", "dev-01", ProjectRole.DEVELOPER)));

        assertThatThrownBy(() -> deploymentService.rollbackRelease(releaseId, "dev-01", "Critical bug"))
                .isInstanceOf(UnauthorizedDeploymentException.class);

        verify(releaseRepository, never()).save(any());
        verify(rollbackRecordRepository, never()).save(any());
    }

    @Test
    void rollbackWithMissingActorIsForbidden() {
        UUID releaseId = UUID.randomUUID();
        ReleaseCandidate release = new ReleaseCandidate(
                releaseId, "payments-app", "v2.3.0", "dev-01", false, ReleaseStatus.DEPLOYED);
        when(releaseRepository.findById(releaseId)).thenReturn(Optional.of(release));

        assertThatThrownBy(() -> deploymentService.rollbackRelease(releaseId, null, "Critical bug"))
                .isInstanceOf(UnauthorizedDeploymentException.class);

        verify(rollbackRecordRepository, never()).save(any());
    }

    @Test
    void rollbackWithBlankReasonIsRejected() {
        UUID releaseId = UUID.randomUUID();
        ReleaseCandidate release = new ReleaseCandidate(
                releaseId, "payments-app", "v2.3.0", "dev-01", false, ReleaseStatus.DEPLOYED);
        when(releaseRepository.findById(releaseId)).thenReturn(Optional.of(release));
        stubOperationsMember("payments-app", "ops-01");

        assertThatThrownBy(() -> deploymentService.rollbackRelease(releaseId, "ops-01", "   "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("reason");
    }

    @Test
    void rollbackWithNullReasonIsRejected() {
        UUID releaseId = UUID.randomUUID();
        ReleaseCandidate release = new ReleaseCandidate(
                releaseId, "payments-app", "v2.3.0", "dev-01", false, ReleaseStatus.DEPLOYED);
        when(releaseRepository.findById(releaseId)).thenReturn(Optional.of(release));
        stubOperationsMember("payments-app", "ops-01");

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
        stubOperationsMember("payments-app", "ops-01");

        assertThatThrownBy(() -> deploymentService.rollbackRelease(releaseId, "ops-01", "Need rollback"))
                .isInstanceOf(InvalidStateTransitionException.class);
    }

    @Test
    void rollbackAlreadyRolledBackReleaseThrowsInvalidStateTransition() {
        UUID releaseId = UUID.randomUUID();
        ReleaseCandidate release = new ReleaseCandidate(
                releaseId, "payments-app", "v2.5.0", "dev-01", false, ReleaseStatus.ROLLED_BACK);
        when(releaseRepository.findById(releaseId)).thenReturn(Optional.of(release));
        stubOperationsMember("payments-app", "ops-01");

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

    @Test
    void rollbackWithReasonLongerThan500CharactersIsRejected() {
        UUID releaseId = UUID.randomUUID();
        ReleaseCandidate release = new ReleaseCandidate(
                releaseId, "payments-app", "v2.3.0", "dev-01", false, ReleaseStatus.DEPLOYED);
        when(releaseRepository.findById(releaseId)).thenReturn(Optional.of(release));
        stubOperationsMember("payments-app", "ops-01");

        String longReason = "a".repeat(501);

        assertThatThrownBy(() -> deploymentService.rollbackRelease(releaseId, "ops-01", longReason))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("500");

        verify(rollbackRecordRepository, never()).save(any());
    }

}
