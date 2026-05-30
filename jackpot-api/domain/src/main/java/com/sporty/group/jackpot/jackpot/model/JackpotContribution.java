package com.sporty.group.jackpot.jackpot.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Record of a single bet's contribution to a jackpot pool.
 *
 * @param betId                the bet that contributed
 * @param userId               the user who placed the bet
 * @param jackpotId            the jackpot contributed to
 * @param stakeAmount          the bet amount
 * @param contributionAmount   the amount added to the pool for this bet
 * @param currentJackpotAmount the pool value after this contribution
 * @param createdAt            when the contribution was made
 */
public record JackpotContribution(
        UUID betId,
        UUID userId,
        UUID jackpotId,
        BigDecimal stakeAmount,
        BigDecimal contributionAmount,
        BigDecimal currentJackpotAmount,
        Instant createdAt
) {
}
