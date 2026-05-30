package com.sporty.group.jackpot.adapters.jackpot.jpa;

import com.sporty.group.jackpot.jackpot.model.Jackpot;
import com.sporty.group.jackpot.jackpot.model.contribution.FixedContributionConfig;
import com.sporty.group.jackpot.jackpot.model.contribution.VariableContributionConfig;
import com.sporty.group.jackpot.jackpot.model.reward.FixedRewardConfig;
import com.sporty.group.jackpot.jackpot.model.reward.VariableRewardConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import(JackpotPersistenceAdapter.class)
class JackpotPersistenceAdapterTest {

    @Autowired
    private JackpotPersistenceAdapter adapter;

    @Test
    void roundTripsFixedContributionConfig() {
        // given
        var id = UUID.randomUUID();
        adapter.save(Jackpot.builder()
                .id(id)
                .initialPoolValue(new BigDecimal("1000.00"))
                .poolLimit(new BigDecimal("5000.00"))
                .contributionConfig(new FixedContributionConfig(new BigDecimal("0.05")))
                .rewardConfig(new FixedRewardConfig(new BigDecimal("0.01")))
                .currentPoolValue(new BigDecimal("1000.00"))
                .build());

        // when
        var loaded = adapter.findById(id).orElseThrow();

        // then
        assertThat(loaded.getInitialPoolValue()).isEqualByComparingTo("1000.00");
        assertThat(loaded.getCurrentPoolValue()).isEqualByComparingTo("1000.00");
        assertThat(loaded.getPoolLimit()).isEqualByComparingTo("5000.00");
        assertThat(loaded.getContributionConfig()).isInstanceOf(FixedContributionConfig.class);
        assertThat(loaded.getContributionConfig().contributionFor(new BigDecimal("200"), BigDecimal.ZERO))
                .isEqualByComparingTo("10.00");
    }

    @Test
    void roundTripsVariableContributionConfig() {
        // given
        var id = UUID.randomUUID();
        adapter.save(Jackpot.builder()
                .id(id)
                .initialPoolValue(new BigDecimal("0.00"))
                .poolLimit(new BigDecimal("5000.00"))
                .contributionConfig(new VariableContributionConfig(new BigDecimal("0.10"), new BigDecimal("0.001")))
                .rewardConfig(new FixedRewardConfig(new BigDecimal("0.01")))
                .currentPoolValue(new BigDecimal("0.00"))
                .build());
        // when
        var loaded = adapter.findById(id).orElseThrow();

        // then
        assertThat(loaded.getContributionConfig()).isInstanceOf(VariableContributionConfig.class);
        var variable = (VariableContributionConfig) loaded.getContributionConfig();
        assertThat(variable.initialPercentage()).isEqualByComparingTo("0.10");
        assertThat(variable.decreaseRate()).isEqualByComparingTo("0.001");
    }

    @Test
    void persistsAnUpdatedPoolValue() {
        // given
        var id = UUID.randomUUID();
        var jackpot = Jackpot.builder()
                .id(id)
                .initialPoolValue(new BigDecimal("1000.00"))
                .poolLimit(new BigDecimal("5000.00"))
                .contributionConfig(new FixedContributionConfig(new BigDecimal("0.10")))
                .rewardConfig(new FixedRewardConfig(new BigDecimal("0.01")))
                .currentPoolValue(new BigDecimal("1000.00"))
                .build();
        jackpot.addContribution(UUID.randomUUID(), UUID.randomUUID(), new BigDecimal("200.00"), java.time.Instant.now());

        // when
        adapter.save(jackpot);

        // then
        assertThat(adapter.findById(id).orElseThrow().getCurrentPoolValue()).isEqualByComparingTo("1020.00");
    }

    @Test
    void fixedRewardConfigHasConstantChanceOfWinningRegardlessThePoolSize() {
        // given
        var id = UUID.randomUUID();
        adapter.save(Jackpot.builder()
                .id(id)
                .initialPoolValue(new BigDecimal("1000.00"))
                .poolLimit(new BigDecimal("5000.00"))
                .contributionConfig(new FixedContributionConfig(new BigDecimal("0.05")))
                .rewardConfig(new FixedRewardConfig(new BigDecimal("0.02")))
                .currentPoolValue(new BigDecimal("1000.00"))
                .build());

        // when
        var loaded = adapter.findById(id).orElseThrow();

        // then
        assertThat(loaded.getRewardConfig()).isInstanceOf(FixedRewardConfig.class);
        assertThat(loaded.getRewardConfig().winningChance(new BigDecimal("1000"), new BigDecimal("5000")))
                .isEqualByComparingTo("0.02");
    }

    @Test
    void variableRewardConfigForcesWinningChanceToOneWhenPoolReachesTheLimit() {
        // given
        var id = UUID.randomUUID();
        adapter.save(Jackpot.builder()
                .id(id)
                .initialPoolValue(new BigDecimal("0.00"))
                .poolLimit(new BigDecimal("5000.00"))
                .contributionConfig(new FixedContributionConfig(new BigDecimal("0.05")))
                .rewardConfig(new VariableRewardConfig(new BigDecimal("0.01"), new BigDecimal("0.0001")))
                .currentPoolValue(new BigDecimal("0.00"))
                .build());

        // when
        var loaded = adapter.findById(id).orElseThrow();

        // then
        assertThat(loaded.getRewardConfig()).isInstanceOf(VariableRewardConfig.class);
        var variable = (VariableRewardConfig) loaded.getRewardConfig();
        assertThat(variable.initialChance()).isEqualByComparingTo("0.01");
        assertThat(variable.increaseRate()).isEqualByComparingTo("0.0001");
        assertThat(loaded.getRewardConfig().winningChance(new BigDecimal("5000"), new BigDecimal("5000")))
                .isEqualByComparingTo("1");
    }
}
