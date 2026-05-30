package com.sporty.group.jackpot.adapters.jackpot.rest.dto;

import com.sporty.group.jackpot.jackpot.model.reward.RewardConfig;
import com.sporty.group.jackpot.jackpot.model.reward.VariableRewardConfig;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

/**
 * Variable reward: chance starts at {@code initialChance} and grows by {@code increaseRate} per unit
 * of pool value, reaching 100% once the pool hits the limit (all fractions, e.g. 0.01 = 1%).
 */
public record VariableRewardConfigRequest(
        @NotNull @PositiveOrZero BigDecimal initialChance,
        @NotNull @PositiveOrZero BigDecimal increaseRate
) implements RewardConfigRequest {

    @Override
    public RewardConfig toDomain() {
        return new VariableRewardConfig(initialChance, increaseRate);
    }
}
