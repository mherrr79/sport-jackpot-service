package com.sporty.group.jackpot.adapters.jackpot.rest.dto;

import com.sporty.group.jackpot.jackpot.model.JackpotReward;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record JackpotRewardResponse(
        UUID betId,
        UUID userId,
        UUID jackpotId,
        BigDecimal rewardAmount,
        Instant createdAt
) {

    public static JackpotRewardResponse from(JackpotReward reward) {
        return new JackpotRewardResponse(
                reward.betId(),
                reward.userId(),
                reward.jackpotId(),
                reward.rewardAmount(),
                reward.createdAt());
    }
}
