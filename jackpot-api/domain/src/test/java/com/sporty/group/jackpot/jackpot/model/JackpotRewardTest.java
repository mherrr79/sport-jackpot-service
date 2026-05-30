package com.sporty.group.jackpot.jackpot.model;

import com.sporty.group.jackpot.jackpot.model.contribution.FixedContributionConfig;
import com.sporty.group.jackpot.jackpot.model.reward.FixedRewardConfig;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class JackpotRewardTest {

    private Jackpot jackpotWithChance(String chance) {
        return Jackpot.builder()
                .id(UUID.randomUUID())
                .initialPoolValue(new BigDecimal("1000.00"))
                .poolLimit(new BigDecimal("5000.00"))
                .contributionConfig(new FixedContributionConfig(new BigDecimal("0.10")))
                .rewardConfig(new FixedRewardConfig(new BigDecimal(chance)))
                .currentPoolValue(new BigDecimal("1000.00"))
                .build();
    }

    @Test
    void winAwardsTheWholePoolAndResetsToInitial() {
        // given
        var jackpot = jackpotWithChance("1.0"); // always wins
        var betId = UUID.randomUUID();
        var userId = UUID.randomUUID();
        var createdAt = Instant.parse("2026-05-29T10:00:00Z");

        // when
        var reward = jackpot.evaluateReward(betId, userId, 0.5, createdAt);

        // then
        assertThat(reward).isNotNull();
        assertThat(reward.betId()).isEqualTo(betId);
        assertThat(reward.userId()).isEqualTo(userId);
        assertThat(reward.rewardAmount()).isEqualByComparingTo("1000.00"); // whole pool
        assertThat(reward.createdAt()).isEqualTo(createdAt);
        assertThat(jackpot.getCurrentPoolValue()).isEqualByComparingTo("1000.00"); // reset to initial
    }

    @Test
    void lossReturnsNullAndLeavesPoolUnchanged() {
        // given
        var jackpot = jackpotWithChance("0.0"); // never wins
        jackpot.addContribution(UUID.randomUUID(), UUID.randomUUID(), new BigDecimal("200.00"), Instant.now());
        var poolBefore = jackpot.getCurrentPoolValue();

        // when
        var reward = jackpot.evaluateReward(UUID.randomUUID(), UUID.randomUUID(), 0.5, Instant.now());

        // then
        assertThat(reward).isNull();
        assertThat(jackpot.getCurrentPoolValue()).isEqualByComparingTo(poolBefore);
    }

    @Test
    void winUsesTheCurrentPoolIncludingPriorContributions() {
        // given
        var jackpot = jackpotWithChance("1.0");
        jackpot.addContribution(UUID.randomUUID(), UUID.randomUUID(), new BigDecimal("500.00"), Instant.now()); // +50 -> 1050

        // when
        var reward = jackpot.evaluateReward(UUID.randomUUID(), UUID.randomUUID(), 0.0, Instant.now());

        // then
        assertThat(reward.rewardAmount()).isEqualByComparingTo("1050.00");
        assertThat(jackpot.getCurrentPoolValue()).isEqualByComparingTo("1000.00"); // reset
    }
}
