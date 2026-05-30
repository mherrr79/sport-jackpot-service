package com.sporty.group.jackpot.jackpot.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Record of a jackpot reward awarded to a bet.
 *
 * @param betId        the winning bet
 * @param userId       the user who placed the bet
 * @param jackpotId    the jackpot that was won
 * @param rewardAmount the amount awarded (the pool value at the time of the win)
 * @param createdAt    when the reward was granted
 */
public record JackpotReward(
        UUID betId,
        UUID userId,
        UUID jackpotId,
        BigDecimal rewardAmount,
        Instant createdAt
) {
}
