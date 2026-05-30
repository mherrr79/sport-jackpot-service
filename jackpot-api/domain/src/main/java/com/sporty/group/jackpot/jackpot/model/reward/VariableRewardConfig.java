package com.sporty.group.jackpot.jackpot.model.reward;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Variable reward chance: starts small and grows as the pool grows; once the pool reaches the
 * jackpot's pool limit the chance is forced to 100%.
 * <p>
 * {@code chance = currentPool >= poolLimit ? 1 : min(1, initialChance + increaseRate * currentPool)}
 *
 * @param initialChance starting winning chance as a fraction (e.g. {@code 0.01} = 1%)
 * @param increaseRate  fraction added to the chance per unit of pool value
 */
public record VariableRewardConfig(BigDecimal initialChance, BigDecimal increaseRate) implements RewardConfig {

    public VariableRewardConfig {
        Objects.requireNonNull(initialChance, "initialChance must not be null");
        Objects.requireNonNull(increaseRate, "increaseRate must not be null");
        if (initialChance.signum() < 0 || initialChance.compareTo(BigDecimal.ONE) > 0) {
            throw new IllegalArgumentException("initialChance must be between 0 and 1, was: " + initialChance);
        }
        if (increaseRate.signum() < 0) {
            throw new IllegalArgumentException("increaseRate must not be negative, was: " + increaseRate);
        }
    }

    @Override
    public BigDecimal winningChance(BigDecimal currentPoolValue, BigDecimal poolLimit) {
        if (currentPoolValue.compareTo(poolLimit) >= 0) {
            return BigDecimal.ONE;
        }
        return initialChance.add(increaseRate.multiply(currentPoolValue)).min(BigDecimal.ONE);
    }
}
