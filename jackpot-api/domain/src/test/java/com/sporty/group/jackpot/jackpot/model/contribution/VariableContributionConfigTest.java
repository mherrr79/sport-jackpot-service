package com.sporty.group.jackpot.jackpot.model.contribution;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class VariableContributionConfigTest {

    // initial 10%, drops 0.001 (0.1 percentage-point) per unit of pool, floored at 0
    private final VariableContributionConfig config = new VariableContributionConfig(
            new BigDecimal("0.10"), new BigDecimal("0.001"));

    @Test
    void contributesMoreWhilePoolIsSmall() {
        // when
        var contribution = config.contributionFor(new BigDecimal("100.00"), new BigDecimal("0"));

        // then
        assertThat(contribution).isEqualByComparingTo("10.00");
    }

    @Test
    void contributesLessAsPoolGrows() {
        // when
        var contribution = config.contributionFor(new BigDecimal("100.00"), new BigDecimal("50"));

        // then
        assertThat(contribution).isEqualByComparingTo("5.00");
    }

    @Test
    void neverGoesNegative() {
        // when
        var contribution = config.contributionFor(new BigDecimal("100.00"), new BigDecimal("1000"));

        // then
        assertThat(contribution).isEqualByComparingTo("0.00");
    }
}
