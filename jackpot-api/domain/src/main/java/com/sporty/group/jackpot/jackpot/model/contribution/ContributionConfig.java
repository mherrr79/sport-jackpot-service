package com.sporty.group.jackpot.jackpot.model.contribution;

import java.math.BigDecimal;

/**
 * Strategy describing how much a bet contributes to a jackpot pool.
 * <p>
 * The assignment currently requires two strategies (fixed and variable), but new ones can be added
 * by simply implementing this interface — the {@code Jackpot} aggregate is agnostic to the concrete
 * strategy used.
 */
public interface ContributionConfig {

    /**
     * @param stake            the bet (stake) amount
     * @param currentPoolValue the jackpot pool value before this contribution
     * @return the amount this bet contributes to the pool
     */
    BigDecimal contributionFor(BigDecimal stake, BigDecimal currentPoolValue);
}
