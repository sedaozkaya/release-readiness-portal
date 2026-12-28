package com.portal.integration;

import com.portal.domain.ApprovalRecord;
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

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ApprovalIntegrationTest {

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

    private UUID releaseId;

    @BeforeEach
    void setUp() {
        approvalRecordRepository.deleteAll();
        checklistItemRepository.deleteAll();
        membershipRepository.deleteAll();
        releaseRepository.deleteAll();

        releaseId = UUID.randomUUID();
        releaseRepository.save(new ReleaseCandidate(
                releaseId,
                "payments-app",
                "v2.3.0",
                "dev-01",
                false,
                ReleaseStatus.READY
        ));
        membershipRepository.saveAll(List.of(
                new ProjectMembership("payments-app", "dev-01", ProjectRole.APPROVER),
                new ProjectMembership("payments-app", "lead-01", ProjectRole.APPROVER)
        ));
        checklistItemRepository.saveAll(List.of(
                new ChecklistItem(releaseId, "unit tests", ChecklistStatus.PASSED, true),
                new ChecklistItem(releaseId, "code review", ChecklistStatus.PASSED, true),
                new ChecklistItem(releaseId, "security scan", ChecklistStatus.PASSED, true)
        ));
    }

    @Test
    void shouldBlockAuthorSelfApprovalWith403() throws Exception {
        mockMvc.perform(post("/api/releases/{id}/approve", releaseId)
                        .header("X-User-Id", "dev-01")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"comment\":\"Self-approval attempt\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Forbidden"));

        ReleaseCandidate persisted = releaseRepository.findById(releaseId).orElseThrow();
        assertEquals(ReleaseStatus.READY, persisted.getStatus());
        assertTrue(approvalRecordRepository.findByReleaseId(releaseId).isEmpty());
    }

    @Test
    void shouldReturn422WhenRequiredChecklistItemFailed() throws Exception {
        checklistItemRepository.deleteAll();
        checklistItemRepository.saveAll(List.of(
                new ChecklistItem(releaseId, "unit tests", ChecklistStatus.PASSED, true),
                new ChecklistItem(releaseId, "security scan", ChecklistStatus.FAILED, true)
        ));

        mockMvc.perform(post("/api/releases/{id}/approve", releaseId)
                        .header("X-User-Id", "lead-01")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"comment\":\"Approving despite failed scan\"}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.status").value(422))
                .andExpect(jsonPath("$.error").value("Unprocessable Entity"))
                .andExpect(jsonPath("$.message", containsString("security scan")));

        ReleaseCandidate persisted = releaseRepository.findById(releaseId).orElseThrow();
        assertEquals(ReleaseStatus.READY, persisted.getStatus());
        assertTrue(approvalRecordRepository.findByReleaseId(releaseId).isEmpty());
    }

    @Test
    void shouldPersistApprovalInH2ForEligibleApprover() throws Exception {
        mockMvc.perform(post("/api/releases/{id}/approve", releaseId)
                        .header("X-User-Id", "lead-01")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"comment\":\"All release gates verified\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.releaseId").value(releaseId.toString()))
                .andExpect(jsonPath("$.status").value("APPROVED"))
                .andExpect(jsonPath("$.approverId").value("lead-01"));

        ReleaseCandidate persisted = releaseRepository.findById(releaseId).orElseThrow();
        assertEquals(ReleaseStatus.APPROVED, persisted.getStatus());
        List<ApprovalRecord> records = approvalRecordRepository.findByReleaseId(releaseId);
        assertEquals(1, records.size());
        assertEquals("lead-01", records.get(0).getApproverId());
    }

    @Test
    void shouldReturn404WhenReleaseCandidateNotFound() throws Exception {
        mockMvc.perform(post("/api/releases/{id}/approve", UUID.randomUUID())
                        .header("X-User-Id", "lead-01"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void shouldReturn409WhenReleaseIsNotReady() throws Exception {
        UUID deployedId = UUID.randomUUID();
        releaseRepository.save(new ReleaseCandidate(
                deployedId, "payments-app", "v2.2.0", "dev-01", false, ReleaseStatus.DEPLOYED
        ));

        mockMvc.perform(post("/api/releases/{id}/approve", deployedId)
                        .header("X-User-Id", "lead-01"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"));

        assertEquals(ReleaseStatus.DEPLOYED, releaseRepository.findById(deployedId).orElseThrow().getStatus());
        assertTrue(approvalRecordRepository.findByReleaseId(deployedId).isEmpty());
    }
    @Test
    void shouldRequireTwoDistinctApprovalsForDataMigrationRelease() throws Exception {
        UUID migrationId = UUID.randomUUID();
        releaseRepository.save(new ReleaseCandidate(
                migrationId,
                "payments-app",
                "v3.0.0",
                "dev-01",
                true,
                ReleaseStatus.READY
        ));
        membershipRepository.save(new ProjectMembership("payments-app", "lead-02", ProjectRole.APPROVER));
        checklistItemRepository.saveAll(List.of(
                new ChecklistItem(migrationId, "unit tests", ChecklistStatus.PASSED, true),
                new ChecklistItem(migrationId, "code review", ChecklistStatus.PASSED, true),
                new ChecklistItem(migrationId, "security scan", ChecklistStatus.PASSED, true)
        ));

        mockMvc.perform(post("/api/releases/{id}/approve", migrationId)
                        .header("X-User-Id", "lead-01")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"comment\":\"First approval\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.releaseId").value(migrationId.toString()))
                .andExpect(jsonPath("$.status").value("PENDING_SECOND_APPROVAL"))
                .andExpect(jsonPath("$.approverId").value("lead-01"));

        mockMvc.perform(post("/api/releases/{id}/approve", migrationId)
                        .header("X-User-Id", "lead-01")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"comment\":\"Duplicate approval attempt\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        mockMvc.perform(post("/api/releases/{id}/approve", migrationId)
                        .header("X-User-Id", "lead-02")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"comment\":\"Second approval\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.releaseId").value(migrationId.toString()))
                .andExpect(jsonPath("$.status").value("APPROVED"))
                .andExpect(jsonPath("$.approverId").value("lead-02"));

        ReleaseCandidate persisted = releaseRepository.findById(migrationId).orElseThrow();
        assertEquals(ReleaseStatus.APPROVED, persisted.getStatus());
        assertEquals(2, approvalRecordRepository.findByReleaseId(migrationId).size());
    }

}
