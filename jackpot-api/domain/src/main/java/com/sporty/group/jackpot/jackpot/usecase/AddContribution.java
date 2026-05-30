package com.sporty.group.jackpot.jackpot.usecase;

import com.sporty.group.common.model.UseCase;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Use case: register a bet's contribution against its matching jackpot pool.
 */
public record AddContribution(UUID betId, UUID userId, UUID jackpotId, BigDecimal amount) implements UseCase {
}
