package com.sporty.group.jackpot.adapters.jackpot.rest.dto;

import com.sporty.group.jackpot.jackpot.model.JackpotReward;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record RewardResponse(
        boolean won,
        UUID betId,
        UUID jackpotId,
        BigDecimal rewardAmount,
        Instant createdAt
) {

    public static RewardResponse from(EvaluateRewardRequest request, JackpotReward reward) {
        if (reward == null) {
            return new RewardResponse(false, request.betId(), request.jackpotId(), null, null);
        }
        return new RewardResponse(true, reward.betId(), reward.jackpotId(), reward.rewardAmount(), reward.createdAt());
    }
}
