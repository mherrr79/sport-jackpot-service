package com.sporty.group.jackpot.adapters.jackpot.jpa.repository;

import java.util.UUID;

import com.sporty.group.jackpot.adapters.jackpot.jpa.entity.JackpotContributionEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JackpotContributionJpaRepository extends JpaRepository<JackpotContributionEntity, UUID> {

    boolean existsByBetId(UUID betId);

    Page<JackpotContributionEntity> findByJackpotId(UUID jackpotId, Pageable pageable);
}
