package com.sporty.group.jackpot.jackpot.usecase;

import com.sporty.group.common.model.UseCase;

import java.util.UUID;

/**
 * Use case: evaluate whether a (contributing) bet wins the jackpot reward.
 */
public record EvaluateReward(UUID betId, UUID userId, UUID jackpotId) implements UseCase {
}
