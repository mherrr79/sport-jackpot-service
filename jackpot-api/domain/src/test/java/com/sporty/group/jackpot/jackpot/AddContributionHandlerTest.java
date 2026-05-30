package com.sporty.group.jackpot.jackpot;

import com.sporty.group.common.utils.DateTimeProvider;
import com.sporty.group.jackpot.jackpot.model.Jackpot;
import com.sporty.group.jackpot.jackpot.model.contribution.FixedContributionConfig;
import com.sporty.group.jackpot.jackpot.model.reward.FixedRewardConfig;
import com.sporty.group.jackpot.jackpot.port.JackpotContributionPort;
import com.sporty.group.jackpot.jackpot.port.JackpotPort;
import com.sporty.group.jackpot.jackpot.usecase.AddContribution;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AddContributionHandlerTest {
    private final JackpotPort jackpotPort = mock(JackpotPort.class);
    private final JackpotContributionPort contributionRepositoryPort = mock(JackpotContributionPort.class);
    private final AddContributionHandler
        handler = new AddContributionHandler(jackpotPort, contributionRepositoryPort);

    @AfterEach
    void resetClock() {
        DateTimeProvider.resetClock();
    }

    @Test
    void contributesToMatchingJackpotAndPersistsBoth() {
        // given
        DateTimeProvider.setClock("2026-05-29T10:00:00Z");
        var jackpotId = UUID.randomUUID();
        var jackpot = Jackpot.builder()
                .id(jackpotId)
                .initialPoolValue(new BigDecimal("1000.00"))
                .poolLimit(new BigDecimal("5000.00"))
                .contributionConfig(new FixedContributionConfig(new BigDecimal("0.10")))
                .rewardConfig(new FixedRewardConfig(new BigDecimal("0.01")))
                .currentPoolValue(new BigDecimal("1000.00"))
                .build();
        when(jackpotPort.findById(jackpotId)).thenReturn(Optional.of(jackpot));

        // when
        var result = handler.handle(new AddContribution(UUID.randomUUID(), UUID.randomUUID(), jackpotId, new BigDecimal("200.00")));

        // then
        assertThat(result).isNotNull();
        assertThat(result.contributionAmount()).isEqualByComparingTo("20.00");
        assertThat(result.currentJackpotAmount()).isEqualByComparingTo("1020.00");
        assertThat(result.createdAt()).isEqualTo(Instant.parse("2026-05-29T10:00:00Z"));
        verify(jackpotPort).save(jackpot);
        verify(contributionRepositoryPort).save(result);
    }

    @Test
    void skipsWhenBetAlreadyContributed() {
        // given
        var betId = UUID.randomUUID();
        var jackpotId = UUID.randomUUID();
        when(contributionRepositoryPort.existsByBetId(betId)).thenReturn(true);

        // when
        var result = handler.handle(new AddContribution(betId, UUID.randomUUID(), jackpotId, new BigDecimal("200.00")));

        // then
        assertThat(result).isNull();
        verify(jackpotPort, never()).findById(any());
        verify(jackpotPort, never()).save(any());
        verify(contributionRepositoryPort, never()).save(any());
    }

    @Test
    void skipsWhenNoMatchingJackpot() {
        // given
        var jackpotId = UUID.randomUUID();
        when(jackpotPort.findById(jackpotId)).thenReturn(Optional.empty());

        // when
        var result = handler.handle(new AddContribution(UUID.randomUUID(), UUID.randomUUID(), jackpotId, new BigDecimal("200.00")));

        // then
        assertThat(result).isNull();
        verify(jackpotPort, never()).save(any());
        verify(contributionRepositoryPort, never()).save(any());
    }
}
