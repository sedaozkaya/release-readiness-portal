package com.portal.controller;

import com.portal.domain.ApprovalRecord;
import com.portal.domain.ReleaseCandidate;
import com.portal.dto.ApprovalRequest;
import com.portal.dto.ApprovalResponse;
import com.portal.exception.ReleaseNotFoundException;
import com.portal.repository.ReleaseCandidateRepository;
import com.portal.service.ApprovalService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/releases")
public class ApprovalController {

    private final ApprovalService approvalService;
    private final ReleaseCandidateRepository releaseRepository;

    public ApprovalController(
            ApprovalService approvalService,
            ReleaseCandidateRepository releaseRepository) {
        this.approvalService = approvalService;
        this.releaseRepository = releaseRepository;
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<ApprovalResponse> approveRelease(
            @PathVariable UUID id,
            @RequestHeader(value = "X-User-Id", required = false) String approverId,
            @RequestBody(required = false) ApprovalRequest request) {
        String comment = request != null ? request.comment() : null;
        ApprovalRecord record = approvalService.approveById(id, approverId, comment);
        ReleaseCandidate updatedRelease = releaseRepository.findById(id)
                .orElseThrow(() -> new ReleaseNotFoundException("Release candidate not found: " + id));
        ApprovalResponse response = new ApprovalResponse(
                record.getReleaseId(),
                updatedRelease.getStatus(),
                record.getId(),
                record.getApproverId(),
                record.getApprovedAt()
        );
        return ResponseEntity.ok(response);
    }
}
