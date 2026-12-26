package com.base.repository;

import com.base.entity.LifePillar;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LifePillarRepository extends JpaRepository<LifePillar, UUID> {
    List<LifePillar> findByUserIdOrderByDisplayOrderAscNameAsc(UUID userId);
    Optional<LifePillar> findByIdAndUserId(UUID id, UUID userId);
}
