package com.sporty.group.jackpot.jackpot.model.reward;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FixedRewardConfigTest {

    @Test
    void returnsAConstantChanceRegardlessOfPool() {
        // given
        var config = new FixedRewardConfig(new BigDecimal("0.05"));

        // then
        assertThat(config.winningChance(new BigDecimal("0"), new BigDecimal("5000"))).isEqualByComparingTo("0.05");
        assertThat(config.winningChance(new BigDecimal("999999"), new BigDecimal("5000"))).isEqualByComparingTo("0.05");
    }

    @Test
    void rejectsChanceOutOfRange() {
        assertThatThrownBy(() -> new FixedRewardConfig(new BigDecimal("1.5")))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
