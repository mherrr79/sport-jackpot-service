package com.sporty.group.jackpot.jackpot.model.contribution;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FixedContributionConfigTest {

    @Test
    void contributesAConstantPercentageOfTheStake() {
        // given
        var config = new FixedContributionConfig(new BigDecimal("0.05"));

        // then
        assertThat(config.contributionFor(new BigDecimal("100.00"), new BigDecimal("0")))
                .isEqualByComparingTo("5.00");
        assertThat(config.contributionFor(new BigDecimal("100.00"), new BigDecimal("999999")))
                .isEqualByComparingTo("5.00");
    }

    @Test
    void roundsToTwoDecimalsHalfUp() {
        // given
        var config = new FixedContributionConfig(new BigDecimal("0.05"));

        // when
        var contribution = config.contributionFor(new BigDecimal("12.34"), BigDecimal.ZERO);

        // then
        assertThat(contribution).isEqualByComparingTo("0.62"); // 0.617 -> 0.62
    }

    @Test
    void rejectsPercentageOutOfRange() {
        assertThatThrownBy(() -> new FixedContributionConfig(new BigDecimal("1.5")))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
