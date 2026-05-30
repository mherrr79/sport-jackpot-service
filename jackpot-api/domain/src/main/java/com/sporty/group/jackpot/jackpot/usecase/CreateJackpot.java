package com.sporty.group.jackpot.jackpot.usecase;

import com.sporty.group.common.model.UseCase;
import com.sporty.group.jackpot.jackpot.model.contribution.ContributionConfig;
import com.sporty.group.jackpot.jackpot.model.reward.RewardConfig;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Use case: create a new jackpot with its initial pool value, pool limit, contribution and reward strategies.
 */
public record CreateJackpot(
        UUID id,
        BigDecimal initialPoolValue,
        BigDecimal poolLimit,
        ContributionConfig contributionConfig,
        RewardConfig rewardConfig
) implements UseCase {
}
