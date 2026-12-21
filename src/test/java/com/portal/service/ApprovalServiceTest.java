package com.portal.service;

import com.portal.domain.ApprovalRecord;
import com.portal.domain.ProjectMembership;
import com.portal.domain.ProjectRole;
import com.portal.domain.ReleaseCandidate;
import com.portal.domain.ReleaseStatus;
import com.portal.exception.InvalidStateTransitionException;
import com.portal.exception.UnauthorizedApprovalException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ApprovalServiceTest {

    private ApprovalService approvalService;
    private ReleaseCandidate paymentsRelease;
    private List<ProjectMembership> memberships;

    @BeforeEach
    void setUp() {
        approvalService = new ApprovalService();
        paymentsRelease = new ReleaseCandidate(
                UUID.randomUUID(),
                "payments-app",
                "v2.3.0",
                "dev-01",
                false,
                ReleaseStatus.READY
        );
        memberships = List.of(
                new ProjectMembership("payments-app", "dev-01", ProjectRole.APPROVER),
                new ProjectMembership("payments-app", "lead-01", ProjectRole.APPROVER),
                new ProjectMembership("payments-app", "ops-01", ProjectRole.OPERATIONS),
                new ProjectMembership("mobile-app", "lead-02", ProjectRole.APPROVER)
        );
    }

    @Test
    void shouldAcceptEligibleProjectApprover() {
        ApprovalRecord record = approvalService.approve(
                paymentsRelease, "lead-01", memberships, "Verified all checks"
        );

        assertEquals(ReleaseStatus.APPROVED, paymentsRelease.getStatus());
        assertNotNull(record.getId());
        assertEquals(paymentsRelease.getId(), record.getReleaseId());
        assertEquals("lead-01", record.getApproverId());
        assertEquals("Verified all checks", record.getComment());
        assertNotNull(record.getApprovedAt());
    }

    @Test
    void shouldBlockSelfApproval() {
        assertThrows(
                UnauthorizedApprovalException.class,
                () -> approvalService.approve(paymentsRelease, "dev-01", memberships, "Self-approving")
        );

        assertEquals(ReleaseStatus.READY, paymentsRelease.getStatus(),
                "Release status must remain READY after rejected self-approval");
    }

    @Test
    void shouldBlockWrongRoleInSameProject() {
        assertThrows(
                UnauthorizedApprovalException.class,
                () -> approvalService.approve(paymentsRelease, "ops-01", memberships, "Ops attempting approval")
        );

        assertEquals(ReleaseStatus.READY, paymentsRelease.getStatus(),
                "Release status must remain READY when approver holds non-APPROVER role");
    }

    @Test
    void shouldBlockApproverFromOtherProject() {
        assertThrows(
                UnauthorizedApprovalException.class,
                () -> approvalService.approve(paymentsRelease, "lead-02", memberships, "Other project approver")
        );

        assertEquals(ReleaseStatus.READY, paymentsRelease.getStatus(),
                "Release status must remain READY when approver belongs only to another project");
    }

    @Test
    void shouldBlockMissingOrBlankIdentity() {
        assertThrows(
                UnauthorizedApprovalException.class,
                () -> approvalService.approve(paymentsRelease, null, memberships, "No user header")
        );
        assertThrows(
                UnauthorizedApprovalException.class,
                () -> approvalService.approve(paymentsRelease, "   ", memberships, "Blank user header")
        );

        assertEquals(ReleaseStatus.READY, paymentsRelease.getStatus(),
                "Release status must remain READY when approver identity is missing");
    }

    @Test
    void shouldBlockWhenMembershipListIsNull() {
        assertThrows(
                UnauthorizedApprovalException.class,
                () -> approvalService.approve(paymentsRelease, "lead-01", null, "No memberships loaded")
        );

        assertEquals(ReleaseStatus.READY, paymentsRelease.getStatus());
    }

    @Test
    void shouldRejectApprovalWhenReleaseIsNotReady() {
        ReleaseCandidate deployedRelease = new ReleaseCandidate(
                UUID.randomUUID(), "payments-app", "v2.2.0", "dev-01", false, ReleaseStatus.DEPLOYED
        );

        assertThrows(
                InvalidStateTransitionException.class,
                () -> approvalService.approve(deployedRelease, "lead-01", memberships, "Approving a deployed release")
        );

        assertEquals(ReleaseStatus.DEPLOYED, deployedRelease.getStatus(),
                "Release status must remain DEPLOYED when approval is not allowed in this state");
    }
}
