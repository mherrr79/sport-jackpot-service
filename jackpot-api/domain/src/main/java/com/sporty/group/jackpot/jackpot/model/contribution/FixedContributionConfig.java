package com.sporty.group.jackpot.jackpot.model.contribution;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Fixed contribution: a constant percentage of the bet amount, regardless of the pool size.
 *
 * @param percentage contribution rate as a fraction (e.g. {@code 0.05} = 5%)
 */
public record FixedContributionConfig(BigDecimal percentage) implements ContributionConfig {

    private static final int MONEY_SCALE = 2;

    public FixedContributionConfig {
        Objects.requireNonNull(percentage, "percentage must not be null");
        if (percentage.signum() < 0 || percentage.compareTo(BigDecimal.ONE) > 0) {
            throw new IllegalArgumentException("percentage must be between 0 and 1, was: " + percentage);
        }
    }

    @Override
    public BigDecimal contributionFor(BigDecimal stake, BigDecimal currentPoolValue) {
        return stake.multiply(percentage).setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }
}
