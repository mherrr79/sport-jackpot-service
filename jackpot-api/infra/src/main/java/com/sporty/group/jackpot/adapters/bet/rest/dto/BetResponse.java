package com.sporty.group.jackpot.adapters.bet.rest.dto;

import com.sporty.group.jackpot.bet.model.Bet;

import java.math.BigDecimal;
import java.util.UUID;

public record BetResponse(UUID betId, UUID userId, UUID jackpotId, BigDecimal amount) {

    public static BetResponse from(Bet bet) {
        return new BetResponse(bet.betId(), bet.userId(), bet.jackpotId(), bet.amount());
    }
}
