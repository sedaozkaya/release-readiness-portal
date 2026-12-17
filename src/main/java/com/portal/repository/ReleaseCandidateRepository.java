package com.portal.repository;

import com.portal.domain.ReleaseCandidate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ReleaseCandidateRepository extends JpaRepository<ReleaseCandidate, UUID> {
}
