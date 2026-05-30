package com.sporty.group.jackpot.bet.usecase;

import com.sporty.group.common.model.UseCase;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Use case: publish a bet so it can be processed for jackpot contribution and reward.
 */
public record CreateBet(UUID betId, UUID userId, UUID jackpotId, BigDecimal amount) implements UseCase {
}
