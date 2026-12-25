package com.portal.integration;

import com.portal.domain.ProjectMembership;
import com.portal.domain.ProjectRole;
import com.portal.domain.ReleaseCandidate;
import com.portal.domain.ReleaseStatus;
import com.portal.repository.ApprovalRecordRepository;
import com.portal.repository.ProjectMembershipRepository;
import com.portal.repository.ReleaseCandidateRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** REQ-04 / SR-05: POST /api/releases/{id}/deploy against H2. */
@SpringBootTest
@AutoConfigureMockMvc
class DeploymentIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ReleaseCandidateRepository releaseRepository;

    @Autowired
    private ProjectMembershipRepository membershipRepository;

    @Autowired
    private ApprovalRecordRepository approvalRecordRepository;

    @BeforeEach
    void setUp() {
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
    void shouldDeployApprovedReleaseForOperationsMember() throws Exception {
        UUID id = givenRelease(ReleaseStatus.APPROVED);

        mockMvc.perform(post("/api/releases/{id}/deploy", id).header("X-User-Id", "ops-01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.releaseId").value(id.toString()))
                .andExpect(jsonPath("$.status").value("DEPLOYED"))
                .andExpect(jsonPath("$.deployedBy").value("ops-01"));

        assertEquals(ReleaseStatus.DEPLOYED, statusOf(id));
    }

    @Test
    void shouldReturn409WhenReleaseIsNotApproved() throws Exception {
        UUID id = givenRelease(ReleaseStatus.READY);

        mockMvc.perform(post("/api/releases/{id}/deploy", id).header("X-User-Id", "ops-01"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        assertEquals(ReleaseStatus.READY, statusOf(id));
    }

    @Test
    void shouldReturn403WhenActorIsNotOperations() throws Exception {
        UUID id = givenRelease(ReleaseStatus.APPROVED);

        mockMvc.perform(post("/api/releases/{id}/deploy", id).header("X-User-Id", "lead-01"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
        mockMvc.perform(post("/api/releases/{id}/deploy", id))
                .andExpect(status().isForbidden());

        assertEquals(ReleaseStatus.APPROVED, statusOf(id));
    }

    @Test
    void shouldReturn404WhenReleaseDoesNotExist() throws Exception {
        mockMvc.perform(post("/api/releases/{id}/deploy", UUID.randomUUID()).header("X-User-Id", "ops-01"))
                .andExpect(status().isNotFound());
    }
}
