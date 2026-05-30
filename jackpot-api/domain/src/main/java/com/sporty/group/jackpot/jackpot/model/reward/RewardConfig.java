package com.sporty.group.jackpot.jackpot.model.reward;

import java.math.BigDecimal;

/**
 * Strategy describing the probability that a bet wins the jackpot reward.
 * <p>
 * Like {@code ContributionConfig}, this is open for new strategies — the {@code Jackpot} aggregate is
 * agnostic to the concrete reward rule used.
 */
public interface RewardConfig {

    /**
     * @param currentPoolValue the current jackpot pool value
     * @param poolLimit        the jackpot's pool limit
     * @return the winning chance as a fraction in [0, 1]
     */
    BigDecimal winningChance(BigDecimal currentPoolValue, BigDecimal poolLimit);
}
