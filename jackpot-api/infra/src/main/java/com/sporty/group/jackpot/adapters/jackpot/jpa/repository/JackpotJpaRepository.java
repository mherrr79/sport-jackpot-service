package com.sporty.group.jackpot.adapters.jackpot.jpa.repository;

import com.sporty.group.jackpot.adapters.jackpot.jpa.entity.JackpotEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface JackpotJpaRepository extends JpaRepository<JackpotEntity, UUID> {
}
