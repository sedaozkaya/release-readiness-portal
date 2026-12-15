package com.portal.service;

import com.portal.domain.ProjectMembership;
import com.portal.domain.ProjectRole;
import com.portal.domain.ReleaseCandidate;
import com.portal.domain.ReleaseStatus;
import com.portal.exception.UnauthorizedApprovalException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ApprovalServiceTest {

    private ApprovalService approvalService;

    @BeforeEach
    void setUp() {
        approvalService = new ApprovalService();
    }

    @Test
    void shouldBlockSelfApproval() {
        ReleaseCandidate release = new ReleaseCandidate(
                UUID.randomUUID(),
                "payments-app",
                "v2.3.0",
                "dev-01",
                false,
                ReleaseStatus.READY
        );
        List<ProjectMembership> memberships = List.of(
                new ProjectMembership("payments-app", "dev-01", ProjectRole.APPROVER),
                new ProjectMembership("payments-app", "lead-01", ProjectRole.APPROVER)
        );

        assertThrows(
                UnauthorizedApprovalException.class,
                () -> approvalService.approve(release, "dev-01", memberships, "Self-approving my own release")
        );

        assertEquals(ReleaseStatus.READY, release.getStatus(),
                "Release status must remain READY after rejected self-approval");
    }
}
