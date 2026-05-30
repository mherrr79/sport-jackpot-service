package com.sporty.group.jackpot.jackpot.model;

import com.sporty.group.jackpot.jackpot.model.contribution.ContributionConfig;
import com.sporty.group.jackpot.jackpot.model.reward.RewardConfig;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Jackpot aggregate. Holds its configuration (initial pool value, pool limit, contribution and reward
 * strategies) and accumulates contributions from bets into {@link #currentPoolValue}. On a winning
 * reward evaluation it awards the pool and resets to {@link #initialPoolValue}.
 */
@Getter
public class Jackpot {
    private final UUID id;
    private final BigDecimal initialPoolValue;
    private final BigDecimal poolLimit;
    private final ContributionConfig contributionConfig;
    private final RewardConfig rewardConfig;

    private BigDecimal currentPoolValue;

    /** Optimistic-lock version carried from persistence; {@code null} for a not-yet-persisted jackpot. */
    private final Long version;


    @Builder
    public Jackpot(UUID id,
                   BigDecimal initialPoolValue,
                   BigDecimal poolLimit,
                   ContributionConfig contributionConfig,
                   RewardConfig rewardConfig,
                   BigDecimal currentPoolValue,
                   Long version) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.initialPoolValue = Objects.requireNonNull(initialPoolValue, "initialPoolValue must not be null");
        this.poolLimit = Objects.requireNonNull(poolLimit, "poolLimit must not be null");
        this.contributionConfig = Objects.requireNonNull(contributionConfig, "contributionConfig must not be null");
        this.rewardConfig = Objects.requireNonNull(rewardConfig, "rewardConfig must not be null");
        this.currentPoolValue = Objects.requireNonNull(currentPoolValue, "currentPoolValue must not be null");
        this.version = version;
    }

    /**
     * Contributes a bet to this jackpot: computes the contribution amount via the configured
     * strategy, adds it to the pool, and returns the resulting {@link JackpotContribution}.
     */
    public JackpotContribution addContribution(UUID betId, UUID userId, BigDecimal stake, Instant createdAt) {
        BigDecimal contributionAmount = contributionConfig.contributionFor(stake, currentPoolValue);
        currentPoolValue = currentPoolValue.add(contributionAmount);
        return new JackpotContribution(betId, userId, id, stake, contributionAmount, currentPoolValue, createdAt);
    }

    /**
     * Evaluates whether a bet wins the jackpot reward, using {@code draw} (a value in [0, 1)) against
     * the configured reward chance. On a win the whole pool is awarded and the pool is reset to its
     * initial value; returns the {@link JackpotReward}. On a loss returns {@code null} and the pool is
     * left unchanged.
     */
    public JackpotReward evaluateReward(UUID betId, UUID userId, double draw, Instant createdAt) {
        BigDecimal chance = rewardConfig.winningChance(currentPoolValue, poolLimit);
        if (BigDecimal.valueOf(draw).compareTo(chance) < 0) {
            BigDecimal rewardAmount = currentPoolValue;
            currentPoolValue = initialPoolValue;
            return new JackpotReward(betId, userId, id, rewardAmount, createdAt);
        }
        return null;
    }
}
