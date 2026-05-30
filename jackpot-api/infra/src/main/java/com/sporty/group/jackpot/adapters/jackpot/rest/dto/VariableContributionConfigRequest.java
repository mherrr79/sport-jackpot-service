package com.sporty.group.jackpot.adapters.jackpot.rest.dto;

import com.sporty.group.jackpot.jackpot.model.contribution.ContributionConfig;
import com.sporty.group.jackpot.jackpot.model.contribution.VariableContributionConfig;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

/**
 * Variable contribution: starts at {@code initialPercentage} and decreases by {@code decreaseRate}
 * per unit of pool value, flooring at 0 (all fractions, e.g. 0.10 = 10%).
 */
public record VariableContributionConfigRequest(
        @NotNull @PositiveOrZero BigDecimal initialPercentage,
        @NotNull @PositiveOrZero BigDecimal decreaseRate
) implements ContributionConfigRequest {

    @Override
    public ContributionConfig toDomain() {
        return new VariableContributionConfig(initialPercentage, decreaseRate);
    }
}
