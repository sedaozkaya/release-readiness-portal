package com.portal.controller;

import com.portal.domain.ApprovalRecord;
import com.portal.domain.ReleaseStatus;
import com.portal.dto.ApprovalRequest;
import com.portal.dto.ApprovalResponse;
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

    public ApprovalController(ApprovalService approvalService) {
        this.approvalService = approvalService;
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<ApprovalResponse> approveRelease(
            @PathVariable UUID id,
            @RequestHeader(value = "X-User-Id", required = false) String approverId,
            @RequestBody(required = false) ApprovalRequest request) {
        String comment = request != null ? request.comment() : null;
        ApprovalRecord record = approvalService.approveById(id, approverId, comment);
        ApprovalResponse response = new ApprovalResponse(
                record.getReleaseId(),
                ReleaseStatus.APPROVED,
                record.getId(),
                record.getApproverId(),
                record.getApprovedAt()
        );
        return ResponseEntity.ok(response);
    }
}
