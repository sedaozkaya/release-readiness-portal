package com.portal.integration;

import com.portal.domain.ProjectMembership;
import com.portal.domain.ProjectRole;
import com.portal.domain.ReleaseCandidate;
import com.portal.domain.ReleaseStatus;
import com.portal.domain.RollbackRecord;
import com.portal.repository.ApprovalRecordRepository;
import com.portal.repository.ProjectMembershipRepository;
import com.portal.repository.ReleaseCandidateRepository;
import com.portal.repository.RollbackRecordRepository;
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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** REQ-05 / SR-06: POST /api/releases/{id}/rollback against H2. */
@SpringBootTest
@AutoConfigureMockMvc
class RollbackIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ReleaseCandidateRepository releaseRepository;

    @Autowired
    private ProjectMembershipRepository membershipRepository;

    @Autowired
    private ApprovalRecordRepository approvalRecordRepository;

    @Autowired
    private RollbackRecordRepository rollbackRecordRepository;

    @BeforeEach
    void setUp() {
        rollbackRecordRepository.deleteAll();
        approvalRecordRepository.deleteAll();
        membershipRepository.deleteAll();
        releaseRepository.deleteAll();
        membershipRepository.saveAll(List.of(
                new ProjectMembership("payments-app", "lead-01", ProjectRole.APPROVER),
                new ProjectMembership("payments-app", "ops-01", ProjectRole.OPERATIONS)
        ));
    }

    private UUID givenRelease(ReleaseStatus status) {
        UUID id = UUID.randomUUID();
        releaseRepository.save(new ReleaseCandidate(id, "payments-app", "v2.4.0", "dev-01", false, status));
        return id;
    }

    private ReleaseStatus statusOf(UUID id) {
        return releaseRepository.findById(id).orElseThrow().getStatus();
    }

    @Test
    void shouldRollbackDeployedReleaseAndPersistRecord() throws Exception {
        UUID id = givenRelease(ReleaseStatus.DEPLOYED);

        mockMvc.perform(post("/api/releases/{id}/rollback", id)
                        .header("X-User-Id", "ops-01")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reason\":\"Critical 500 errors in checkout\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.releaseId").value(id.toString()))
                .andExpect(jsonPath("$.status").value("ROLLED_BACK"))
                .andExpect(jsonPath("$.rolledBackBy").value("ops-01"))
                .andExpect(jsonPath("$.reason").value("Critical 500 errors in checkout"));

        assertEquals(ReleaseStatus.ROLLED_BACK, statusOf(id));
        List<RollbackRecord> records = rollbackRecordRepository.findByReleaseId(id);
        assertEquals(1, records.size());
        assertEquals("ops-01", records.get(0).getActorId());
        assertEquals("Critical 500 errors in checkout", records.get(0).getReason());
        assertNotNull(records.get(0).getRolledBackAt());
    }

    @Test
    void shouldReturn400WhenReasonIsBlankOrTooLong() throws Exception {
        UUID id = givenRelease(ReleaseStatus.DEPLOYED);

        mockMvc.perform(post("/api/releases/{id}/rollback", id)
                        .header("X-User-Id", "ops-01")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reason\":\"   \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        String longReason = "a".repeat(501);
        mockMvc.perform(post("/api/releases/{id}/rollback", id)
                        .header("X-User-Id", "ops-01")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reason\":\"" + longReason + "\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        assertEquals(ReleaseStatus.DEPLOYED, statusOf(id));
        assertTrue(rollbackRecordRepository.findByReleaseId(id).isEmpty());
    }

    @Test
    void shouldReturn403WhenActorIsNotOperationsOrMissing() throws Exception {
        UUID id = givenRelease(ReleaseStatus.DEPLOYED);

        mockMvc.perform(post("/api/releases/{id}/rollback", id)
                        .header("X-User-Id", "lead-01")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reason\":\"Need rollback\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        mockMvc.perform(post("/api/releases/{id}/rollback", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reason\":\"Need rollback\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        assertEquals(ReleaseStatus.DEPLOYED, statusOf(id));
        assertTrue(rollbackRecordRepository.findByReleaseId(id).isEmpty());
    }

    @Test
    void shouldReturn409WhenReleaseIsNotDeployedOrAlreadyRolledBack() throws Exception {
        UUID approvedId = givenRelease(ReleaseStatus.APPROVED);
        mockMvc.perform(post("/api/releases/{id}/rollback", approvedId)
                        .header("X-User-Id", "ops-01")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reason\":\"Need rollback\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
        assertEquals(ReleaseStatus.APPROVED, statusOf(approvedId));

        UUID rolledBackId = givenRelease(ReleaseStatus.ROLLED_BACK);
        mockMvc.perform(post("/api/releases/{id}/rollback", rolledBackId)
                        .header("X-User-Id", "ops-01")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reason\":\"Second rollback\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
        assertEquals(ReleaseStatus.ROLLED_BACK, statusOf(rolledBackId));
    }

    @Test
    void shouldReturn404WhenReleaseDoesNotExist() throws Exception {
        mockMvc.perform(post("/api/releases/{id}/rollback", UUID.randomUUID())
                        .header("X-User-Id", "ops-01")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reason\":\"Need rollback\"}"))
                .andExpect(status().isNotFound());
    }
}
