package com.sporty.group.jackpot.adapters.jackpot.jpa.repository;

import java.util.UUID;

import com.sporty.group.jackpot.adapters.jackpot.jpa.entity.JackpotRewardEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JackpotRewardJpaRepository extends JpaRepository<JackpotRewardEntity, UUID> {

    Page<JackpotRewardEntity> findByJackpotId(UUID jackpotId, Pageable pageable);
}
