package com.portal.controller;

import com.portal.domain.ReleaseCandidate;
import com.portal.dto.DeploymentResponse;
import com.portal.service.DeploymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/releases")
public class DeploymentController {

    private final DeploymentService deploymentService;

    public DeploymentController(DeploymentService deploymentService) {
        this.deploymentService = deploymentService;
    }

    @PostMapping("/{id}/deploy")
    public ResponseEntity<DeploymentResponse> deployRelease(
            @PathVariable UUID id,
            @RequestHeader(value = "X-User-Id", required = false) String actorId) {
        ReleaseCandidate release = deploymentService.deployRelease(id, actorId);
        return ResponseEntity.ok(new DeploymentResponse(release.getId(), release.getStatus(), actorId));
    }
}
