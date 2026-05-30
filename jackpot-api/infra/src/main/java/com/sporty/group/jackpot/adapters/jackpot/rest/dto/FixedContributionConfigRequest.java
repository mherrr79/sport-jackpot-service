package com.sporty.group.jackpot.adapters.jackpot.rest.dto;

import com.sporty.group.jackpot.jackpot.model.contribution.ContributionConfig;
import com.sporty.group.jackpot.jackpot.model.contribution.FixedContributionConfig;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

/**
 * Fixed contribution: a constant {@code percentage} (fraction, e.g. 0.05 = 5%) of the bet amount.
 */
public record FixedContributionConfigRequest(
        @NotNull @PositiveOrZero BigDecimal percentage
) implements ContributionConfigRequest {

    @Override
    public ContributionConfig toDomain() {
        return new FixedContributionConfig(percentage);
    }
}
