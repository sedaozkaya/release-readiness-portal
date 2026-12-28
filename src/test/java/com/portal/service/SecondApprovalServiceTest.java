package com.portal.service;

import com.portal.domain.ApprovalRecord;
import com.portal.domain.ProjectMembership;
import com.portal.domain.ProjectRole;
import com.portal.domain.ReleaseCandidate;
import com.portal.domain.ReleaseStatus;
import com.portal.exception.UnauthorizedApprovalException;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SecondApprovalServiceTest {

    private final ApprovalService approvalService = new ApprovalService();

    private List<ProjectMembership> memberships() {
        return List.of(
                new ProjectMembership("payments-app", "dev-01", ProjectRole.DEVELOPER),
                new ProjectMembership("payments-app", "lead-01", ProjectRole.APPROVER),
                new ProjectMembership("payments-app", "lead-02", ProjectRole.APPROVER)
        );
    }

    @Test
    void dataMigrationReleaseMovesToPendingSecondApprovalOnFirstApproval() {
        ReleaseCandidate release = new ReleaseCandidate(
                UUID.randomUUID(), "payments-app", "v3.0.0", "dev-01", true, ReleaseStatus.READY);

        ApprovalRecord record = approvalService.approve(release, "lead-01", memberships(), "First approval");

        assertThat(release.getStatus()).isEqualTo(ReleaseStatus.PENDING_SECOND_APPROVAL);
        assertThat(record.getApproverId()).isEqualTo("lead-01");
    }

    @Test
    void distinctSecondApproverCompletesApprovalForDataMigrationRelease() {
        ReleaseCandidate release = new ReleaseCandidate(
                UUID.randomUUID(), "payments-app", "v3.0.0", "dev-01", true, ReleaseStatus.PENDING_SECOND_APPROVAL);

        ApprovalRecord record = approvalService.approve(release, "lead-02", memberships(), "Second approval");

        assertThat(release.getStatus()).isEqualTo(ReleaseStatus.APPROVED);
        assertThat(record.getApproverId()).isEqualTo("lead-02");
    }

    @Test
    void sameApproverCannotGiveSecondApproval() {
        ReleaseCandidate release = new ReleaseCandidate(
                UUID.randomUUID(), "payments-app", "v3.0.0", "dev-01", true, ReleaseStatus.READY);

        approvalService.approve(release, "lead-01", memberships(), "First approval");

        assertThatThrownBy(() -> approvalService.approve(release, "lead-01", memberships(), "Duplicate approval"))
                .isInstanceOf(UnauthorizedApprovalException.class);
    }

    @Test
    void standardReleaseStillTransitionsDirectlyToApproved() {
        ReleaseCandidate release = new ReleaseCandidate(
                UUID.randomUUID(), "payments-app", "v2.9.0", "dev-01", false, ReleaseStatus.READY);

        approvalService.approve(release, "lead-01", memberships(), "LGTM");

        assertThat(release.getStatus()).isEqualTo(ReleaseStatus.APPROVED);
    }
}
