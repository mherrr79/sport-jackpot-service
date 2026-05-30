package com.sporty.group.jackpot.jackpot.model.contribution;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Variable contribution: the contribution percentage starts at {@code initialPercentage} and decreases
 * at a fixed rate as the pool grows, flooring at 0 (a bet then contributes nothing, never a negative).
 * <p>
 * {@code effectivePercentage = max(0, initialPercentage - decreaseRate * currentPoolValue)}
 *
 * @param initialPercentage starting contribution rate as a fraction (e.g. {@code 0.10} = 10%)
 * @param decreaseRate      fraction by which the rate drops per unit of pool value
 */
public record VariableContributionConfig(
        BigDecimal initialPercentage,
        BigDecimal decreaseRate
) implements ContributionConfig {

    private static final int MONEY_SCALE = 2;

    public VariableContributionConfig {
        Objects.requireNonNull(initialPercentage, "initialPercentage must not be null");
        Objects.requireNonNull(decreaseRate, "decreaseRate must not be null");
        if (initialPercentage.signum() < 0 || initialPercentage.compareTo(BigDecimal.ONE) > 0) {
            throw new IllegalArgumentException("initialPercentage must be between 0 and 1, was: " + initialPercentage);
        }
        if (decreaseRate.signum() < 0) {
            throw new IllegalArgumentException("decreaseRate must not be negative, was: " + decreaseRate);
        }
    }

    @Override
    public BigDecimal contributionFor(BigDecimal stake, BigDecimal currentPoolValue) {
        BigDecimal effectivePercentage = initialPercentage.subtract(decreaseRate.multiply(currentPoolValue));
        if (effectivePercentage.signum() < 0) {
            effectivePercentage = BigDecimal.ZERO;
        }
        return stake.multiply(effectivePercentage).setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }
}
