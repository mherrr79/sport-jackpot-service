package com.sporty.group.jackpot.adapters.jackpot.rest.dto;

import com.sporty.group.jackpot.jackpot.usecase.EvaluateReward;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record EvaluateRewardRequest(
        @NotNull UUID betId,
        @NotNull UUID userId,
        @NotNull UUID jackpotId
) {

    public EvaluateReward toUseCase() {
        return new EvaluateReward(betId, userId, jackpotId);
    }
}
