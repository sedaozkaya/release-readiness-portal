package com.portal.acceptance;

import com.portal.domain.ChecklistItem;
import com.portal.domain.ChecklistStatus;
import com.portal.domain.ProjectMembership;
import com.portal.domain.ProjectRole;
import com.portal.domain.ReleaseCandidate;
import com.portal.domain.ReleaseStatus;
import com.portal.repository.ApprovalRecordRepository;
import com.portal.repository.ChecklistItemRepository;
import com.portal.repository.ProjectMembershipRepository;
import com.portal.repository.ReleaseCandidateRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ApprovalEligibilityAcceptanceTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ReleaseCandidateRepository releaseRepository;

    @Autowired
    private ProjectMembershipRepository membershipRepository;

    @Autowired
    private ApprovalRecordRepository approvalRecordRepository;

    @Autowired
    private ChecklistItemRepository checklistItemRepository;

    @BeforeEach
    void setUp() {
        approvalRecordRepository.deleteAll();
        checklistItemRepository.deleteAll();
        membershipRepository.deleteAll();
        releaseRepository.deleteAll();
    }

    @Test
    void shouldEnforceEndToEndApproverEligibilityBeforeAcceptingEligibleApprover() throws Exception {
        // Given: Payments App release v2.3.0 authored by dev-01 in READY state (docs/proposal.md Section 11)
        UUID releaseId = UUID.randomUUID();
        releaseRepository.save(new ReleaseCandidate(
                releaseId, "payments-app", "v2.3.0", "dev-01", false, ReleaseStatus.READY
        ));
        membershipRepository.saveAll(List.of(
                new ProjectMembership("payments-app", "dev-01", ProjectRole.DEVELOPER),
                new ProjectMembership("payments-app", "lead-01", ProjectRole.APPROVER),
                new ProjectMembership("payments-app", "ops-01", ProjectRole.OPERATIONS),
                new ProjectMembership("mobile-app", "lead-02", ProjectRole.APPROVER)
        ));
        checklistItemRepository.saveAll(List.of(
                new ChecklistItem(releaseId, "unit tests", ChecklistStatus.PASSED, true),
                new ChecklistItem(releaseId, "code review", ChecklistStatus.PASSED, true),
                new ChecklistItem(releaseId, "security scan", ChecklistStatus.PASSED, true)
        ));

        // When / Then 1: Author (dev-01), wrong role (ops-01), other project approver (lead-02),
        // and unauthenticated caller are all rejected with 403 and state remains unchanged
        for (String unauthorizedUser : List.of("dev-01", "ops-01", "lead-02")) {
            mockMvc.perform(post("/api/releases/{id}/approve", releaseId)
                            .header("X-User-Id", unauthorizedUser))
                    .andExpect(status().isForbidden());
        }
        mockMvc.perform(post("/api/releases/{id}/approve", releaseId))
                .andExpect(status().isForbidden());

        assertEquals(ReleaseStatus.READY, releaseRepository.findById(releaseId).orElseThrow().getStatus());
        assertEquals(0, approvalRecordRepository.findByReleaseId(releaseId).size());

        // When / Then 2: Eligible project approver (lead-01) approves and transitions release to APPROVED
        mockMvc.perform(post("/api/releases/{id}/approve", releaseId)
                        .header("X-User-Id", "lead-01")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"comment\":\"Approved for production deployment\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"))
                .andExpect(jsonPath("$.approverId").value("lead-01"));

        assertEquals(ReleaseStatus.APPROVED, releaseRepository.findById(releaseId).orElseThrow().getStatus());
        assertEquals(1, approvalRecordRepository.findByReleaseId(releaseId).size());
    }
}
