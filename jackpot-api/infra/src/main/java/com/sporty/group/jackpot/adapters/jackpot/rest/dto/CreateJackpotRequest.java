package com.sporty.group.jackpot.adapters.jackpot.rest.dto;

import com.sporty.group.jackpot.jackpot.usecase.CreateJackpot;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Request to create a jackpot. {@code id} is optional (generated when omitted). {@code contribution}
 * carries the polymorphic contribution configuration (fixed or variable).
 */
public record CreateJackpotRequest(
        UUID id,
        @NotNull @PositiveOrZero BigDecimal initialPoolValue,
        @NotNull @Positive BigDecimal poolLimit,
        @NotNull @Valid ContributionConfigRequest contribution,
        @NotNull @Valid RewardConfigRequest reward
) {

    public CreateJackpot toUseCase() {
        return new CreateJackpot(
                id != null ? id : UUID.randomUUID(),
                initialPoolValue,
                poolLimit,
                contribution.toDomain(),
                reward.toDomain());
    }
}
