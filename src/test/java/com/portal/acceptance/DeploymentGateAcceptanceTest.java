package com.portal.acceptance;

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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class DeploymentGateAcceptanceTest {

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
    }

    @Test
    void releaseGoesLiveOnlyAfterApprovalAndOnlyByProjectOperations() throws Exception {
        // Given: SRS SR-05 example - payments-app v2.4.0 is READY (not yet approved)
        UUID releaseId = UUID.randomUUID();
        releaseRepository.save(new ReleaseCandidate(
                releaseId, "payments-app", "v2.4.0", "dev-01", false, ReleaseStatus.READY));
        membershipRepository.saveAll(List.of(
                new ProjectMembership("payments-app", "lead-01", ProjectRole.APPROVER),
                new ProjectMembership("payments-app", "ops-01", ProjectRole.OPERATIONS),
                new ProjectMembership("mobile-app", "ops-02", ProjectRole.OPERATIONS)
        ));

        // When / Then 1: ops-01 tries to deploy before approval -> 409, state stays READY
        mockMvc.perform(post("/api/releases/{id}/deploy", releaseId).header("X-User-Id", "ops-01"))
                .andExpect(status().isConflict());
        assertEquals(ReleaseStatus.READY, statusOf(releaseId));

        // Given: the release has been approved (REQ-01..03 path)
        ReleaseCandidate release = releaseRepository.findById(releaseId).orElseThrow();
        release.transitionTo(ReleaseStatus.APPROVED);
        releaseRepository.save(release);

        // When / Then 2: approver of the project and operations of another project -> 403
        for (String user : List.of("lead-01", "ops-02")) {
            mockMvc.perform(post("/api/releases/{id}/deploy", releaseId).header("X-User-Id", user))
                    .andExpect(status().isForbidden());
        }
        assertEquals(ReleaseStatus.APPROVED, statusOf(releaseId));

        // When / Then 3: ops-01 deploys -> DEPLOYED; a second deploy is refused with 409
        mockMvc.perform(post("/api/releases/{id}/deploy", releaseId).header("X-User-Id", "ops-01"))
                .andExpect(status().isOk());
        assertEquals(ReleaseStatus.DEPLOYED, statusOf(releaseId));

        mockMvc.perform(post("/api/releases/{id}/deploy", releaseId).header("X-User-Id", "ops-01"))
                .andExpect(status().isConflict());
    }

    private ReleaseStatus statusOf(UUID id) {
        return releaseRepository.findById(id).orElseThrow().getStatus();
    }
}
