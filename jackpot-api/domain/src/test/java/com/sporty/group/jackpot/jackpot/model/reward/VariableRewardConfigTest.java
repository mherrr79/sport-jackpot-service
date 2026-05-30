package com.sporty.group.jackpot.jackpot.model.reward;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class VariableRewardConfigTest {

    // given: 1% base, +0.0001 per unit of pool
    private final VariableRewardConfig config = new VariableRewardConfig(
            new BigDecimal("0.01"), new BigDecimal("0.0001"));

    private final BigDecimal limit = new BigDecimal("5000");

    @Test
    void chanceIsSmallWhilePoolIsSmall() {
        // when
        var chance = config.winningChance(new BigDecimal("0"), limit);

        // then
        assertThat(chance).isEqualByComparingTo("0.01");
    }

    @Test
    void chanceGrowsWithThePool() {
        // when
        var chance = config.winningChance(new BigDecimal("1000"), limit);

        // then
        assertThat(chance).isEqualByComparingTo("0.11");
    }

    @Test
    void chanceIs100PercentWhenPoolReachesTheLimit() {
        assertThat(config.winningChance(limit, limit)).isEqualByComparingTo("1");
        assertThat(config.winningChance(new BigDecimal("6000"), limit)).isEqualByComparingTo("1");
    }

    @Test
    void chanceIsCappedAtOneEvenBelowTheLimit() {
        // given
        var steep = new VariableRewardConfig(new BigDecimal("0.5"), new BigDecimal("0.001"));

        // when
        var chance = steep.winningChance(new BigDecimal("4000"), limit);

        // then
        assertThat(chance).isEqualByComparingTo("1");
    }
}
