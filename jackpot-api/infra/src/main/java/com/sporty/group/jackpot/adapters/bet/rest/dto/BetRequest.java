package com.sporty.group.jackpot.adapters.bet.rest.dto;

import com.sporty.group.jackpot.bet.usecase.CreateBet;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.UUID;

public record BetRequest(
        @NotNull UUID betId,
        @NotNull UUID userId,
        @NotNull UUID jackpotId,
        @NotNull @Positive BigDecimal amount
) {

    public CreateBet toUseCase() {
        return new CreateBet(betId, userId, jackpotId, amount);
    }
}
