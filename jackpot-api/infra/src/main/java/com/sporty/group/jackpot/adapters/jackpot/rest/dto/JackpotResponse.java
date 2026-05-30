package com.sporty.group.jackpot.adapters.jackpot.rest.dto;

import com.sporty.group.jackpot.jackpot.model.Jackpot;

import java.math.BigDecimal;
import java.util.UUID;

public record JackpotResponse(
        UUID id,
        BigDecimal initialPoolValue,
        BigDecimal currentPoolValue,
        BigDecimal poolLimit,
        String contributionType,
        String rewardType
) {

    public static JackpotResponse from(Jackpot jackpot) {
        return new JackpotResponse(
                jackpot.getId(),
                jackpot.getInitialPoolValue(),
                jackpot.getCurrentPoolValue(),
                jackpot.getPoolLimit(),
                jackpot.getContributionConfig().getClass().getSimpleName(),
                jackpot.getRewardConfig().getClass().getSimpleName());
    }
}
