package com.sporty.group.jackpot.adapters.jackpot.rest.dto;

import com.sporty.group.jackpot.jackpot.model.reward.FixedRewardConfig;
import com.sporty.group.jackpot.jackpot.model.reward.RewardConfig;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

/**
 * Fixed reward: a constant winning {@code chance} (fraction, e.g. 0.01 = 1%).
 */
public record FixedRewardConfigRequest(
        @NotNull @PositiveOrZero BigDecimal chance
) implements RewardConfigRequest {

    @Override
    public RewardConfig toDomain() {
        return new FixedRewardConfig(chance);
    }
}
