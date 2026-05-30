package com.sporty.group.jackpot.adapters.jackpot.jpa.entity;

import com.sporty.group.jackpot.jackpot.model.JackpotReward;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Persistence representation of a jackpot reward (append-only).
 */
@Entity
@Table(name = "jackpot_rewards")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class JackpotRewardEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private UUID betId;
    private UUID userId;
    private UUID jackpotId;
    private BigDecimal rewardAmount;
    private Instant createdAt;

    public JackpotReward toModel() {
        return new JackpotReward(betId, userId, jackpotId, rewardAmount, createdAt);
    }
}
