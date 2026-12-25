package com.portal.repository;

import com.portal.domain.RollbackRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RollbackRecordRepository extends JpaRepository<RollbackRecord, UUID> {
    List<RollbackRecord> findByReleaseId(UUID releaseId);
}
