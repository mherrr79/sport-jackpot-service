package com.sporty.group.jackpot.bet.model;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * A bet placed by a user against a jackpot.
 *
 * @param betId     unique identifier of the bet
 * @param userId    identifier of the user who placed the bet
 * @param jackpotId identifier of the jackpot the bet contributes to
 * @param amount    the stake amount of the bet
 */
public record Bet(UUID betId, UUID userId, UUID jackpotId, BigDecimal amount) {
}
