package com.sporty.group.jackpot.jackpot.model.reward;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Fixed reward chance: a constant winning probability, independent of the pool size.
 *
 * @param chance winning chance as a fraction (e.g. {@code 0.01} = 1%)
 */
public record FixedRewardConfig(BigDecimal chance) implements RewardConfig {

    public FixedRewardConfig {
        Objects.requireNonNull(chance, "chance must not be null");
        if (chance.signum() < 0 || chance.compareTo(BigDecimal.ONE) > 0) {
            throw new IllegalArgumentException("chance must be between 0 and 1, was: " + chance);
        }
    }

    @Override
    public BigDecimal winningChance(BigDecimal currentPoolValue, BigDecimal poolLimit) {
        return chance;
    }
}
