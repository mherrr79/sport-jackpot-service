package com.sporty.group.jackpot.adapters.jackpot.rest.dto;

import com.sporty.group.jackpot.jackpot.model.JackpotContribution;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record JackpotContributionResponse(
        UUID betId,
        UUID userId,
        UUID jackpotId,
        BigDecimal stakeAmount,
        BigDecimal contributionAmount,
        BigDecimal currentJackpotAmount,
        Instant createdAt
) {

    public static JackpotContributionResponse from(JackpotContribution contribution) {
        return new JackpotContributionResponse(
                contribution.betId(),
                contribution.userId(),
                contribution.jackpotId(),
                contribution.stakeAmount(),
                contribution.contributionAmount(),
                contribution.currentJackpotAmount(),
                contribution.createdAt());
    }
}
