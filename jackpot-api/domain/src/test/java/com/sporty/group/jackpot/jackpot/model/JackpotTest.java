package com.sporty.group.jackpot.jackpot.model;

import com.sporty.group.jackpot.jackpot.model.contribution.FixedContributionConfig;
import com.sporty.group.jackpot.jackpot.model.reward.FixedRewardConfig;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class JackpotTest {

    @Test
    void addContributionGrowsThePoolAndProducesContributionRecord() {
        // given
        var jackpotId = UUID.randomUUID();
        var jackpot = Jackpot.builder()
                .id(jackpotId)
                .initialPoolValue(new BigDecimal("1000.00"))
                .poolLimit(new BigDecimal("5000.00"))
                .contributionConfig(new FixedContributionConfig(new BigDecimal("0.10")))
                .rewardConfig(new FixedRewardConfig(new BigDecimal("0.01")))
                .currentPoolValue(new BigDecimal("1000.00"))
                .build();
        var betId = UUID.randomUUID();
        var userId = UUID.randomUUID();
        var createdAt = Instant.parse("2026-05-29T10:00:00Z");

        // when
        var contribution = jackpot.addContribution(betId, userId, new BigDecimal("200.00"), createdAt);

        // then
        assertThat(jackpot.getCurrentPoolValue()).isEqualByComparingTo("1020.00");
        assertThat(contribution.betId()).isEqualTo(betId);
        assertThat(contribution.userId()).isEqualTo(userId);
        assertThat(contribution.jackpotId()).isEqualTo(jackpotId);
        assertThat(contribution.stakeAmount()).isEqualByComparingTo("200.00");
        assertThat(contribution.contributionAmount()).isEqualByComparingTo("20.00");
        assertThat(contribution.currentJackpotAmount()).isEqualByComparingTo("1020.00");
        assertThat(contribution.createdAt()).isEqualTo(createdAt);
    }

    @Test
    void contributionsAccumulate() {
        // given
        var jackpot = Jackpot.builder()
                .id(UUID.randomUUID())
                .initialPoolValue(new BigDecimal("0.00"))
                .poolLimit(new BigDecimal("5000.00"))
                .contributionConfig(new FixedContributionConfig(new BigDecimal("0.50")))
                .rewardConfig(new FixedRewardConfig(new BigDecimal("0.01")))
                .currentPoolValue(new BigDecimal("0.00"))
                .build();

        // when
        jackpot.addContribution(UUID.randomUUID(), UUID.randomUUID(), new BigDecimal("100.00"), Instant.now());
        jackpot.addContribution(UUID.randomUUID(), UUID.randomUUID(), new BigDecimal("100.00"), Instant.now());

        // then
        assertThat(jackpot.getCurrentPoolValue()).isEqualByComparingTo("100.00"); // 50 + 50
    }
}
