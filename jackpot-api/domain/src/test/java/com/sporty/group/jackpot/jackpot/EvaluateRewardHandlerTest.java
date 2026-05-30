package com.sporty.group.jackpot.jackpot;

import com.sporty.group.common.exceptions.SportyBackendNotFoundException;
import com.sporty.group.common.utils.DateTimeProvider;
import com.sporty.group.jackpot.jackpot.model.Jackpot;
import com.sporty.group.jackpot.jackpot.model.JackpotReward;
import com.sporty.group.jackpot.jackpot.model.contribution.FixedContributionConfig;
import com.sporty.group.jackpot.jackpot.model.reward.FixedRewardConfig;
import com.sporty.group.jackpot.jackpot.port.JackpotPort;
import com.sporty.group.jackpot.jackpot.port.JackpotRewardPort;
import com.sporty.group.jackpot.jackpot.port.RandomGenerator;
import com.sporty.group.jackpot.jackpot.usecase.EvaluateReward;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EvaluateRewardHandlerTest {

    private final JackpotPort jackpotPort = mock(JackpotPort.class);
    private final JackpotRewardPort rewardPort = mock(JackpotRewardPort.class);
    private final RandomGenerator randomGenerator = mock(RandomGenerator.class);
    private final EvaluateRewardHandler handler =
            new EvaluateRewardHandler(jackpotPort, rewardPort, randomGenerator);

    @AfterEach
    void resetClock() {
        DateTimeProvider.resetClock();
    }

    private Jackpot jackpot(UUID id, String chance) {
        return Jackpot.builder()
                .id(id)
                .initialPoolValue(new BigDecimal("1000.00"))
                .poolLimit(new BigDecimal("5000.00"))
                .contributionConfig(new FixedContributionConfig(new BigDecimal("0.10")))
                .rewardConfig(new FixedRewardConfig(new BigDecimal(chance)))
                .currentPoolValue(new BigDecimal("1000.00"))
                .build();
    }

    @Test
    void onWinPersistsResetJackpotAndRewardAndReturnsReward() {
        // given
        DateTimeProvider.setClock("2026-05-29T10:00:00Z");
        var jackpotId = UUID.randomUUID();
        when(jackpotPort.findById(jackpotId)).thenReturn(Optional.of(jackpot(jackpotId, "1.0")));
        when(randomGenerator.nextDouble()).thenReturn(0.5);

        // when
        JackpotReward reward = handler.handle(new EvaluateReward(UUID.randomUUID(), UUID.randomUUID(), jackpotId));

        // then
        assertThat(reward).isNotNull();
        assertThat(reward.rewardAmount()).isEqualByComparingTo("1000.00");
        verify(jackpotPort).save(any(Jackpot.class));
        verify(rewardPort).save(reward);
    }

    @Test
    void onLossPersistsNothingAndReturnsNull() {
        // given
        var jackpotId = UUID.randomUUID();
        when(jackpotPort.findById(jackpotId)).thenReturn(Optional.of(jackpot(jackpotId, "0.0")));
        when(randomGenerator.nextDouble()).thenReturn(0.5);

        // when
        JackpotReward reward = handler.handle(new EvaluateReward(UUID.randomUUID(), UUID.randomUUID(), jackpotId));

        // then
        assertThat(reward).isNull();
        verify(jackpotPort, never()).save(any());
        verify(rewardPort, never()).save(any());
    }

    @Test
    void throwsWhenJackpotNotFound() {
        // given
        var jackpotId = UUID.randomUUID();
        when(jackpotPort.findById(jackpotId)).thenReturn(Optional.empty());

        // then
        assertThatThrownBy(() ->
                handler.handle(new EvaluateReward(UUID.randomUUID(), UUID.randomUUID(), jackpotId)))
                .isInstanceOf(SportyBackendNotFoundException.class);
    }
}
