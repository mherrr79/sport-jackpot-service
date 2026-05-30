package com.sporty.group.jackpot.adapters.jackpot.jpa;

import com.sporty.group.jackpot.adapters.jackpot.jpa.repository.JackpotContributionJpaRepository;
import com.sporty.group.jackpot.jackpot.model.JackpotContribution;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@Import(JackpotContributionPersistenceAdapter.class)
class JackpotContributionPersistenceAdapterTest {

    @Autowired
    private JackpotContributionPersistenceAdapter adapter;
    @Autowired
    private JackpotContributionJpaRepository repository;

    private static JackpotContribution contribution(UUID betId) {
        return new JackpotContribution(
                betId,
                UUID.randomUUID(),
                UUID.randomUUID(),
                new BigDecimal("200.00"),
                new BigDecimal("20.00"),
                new BigDecimal("1020.00"),
                Instant.parse("2026-05-29T10:00:00Z"));
    }

    @Test
    void existsByBetIdReflectsSavedContributions() {
        // given
        var betId = UUID.randomUUID();
        assertThat(adapter.existsByBetId(betId)).isFalse();

        // when its contribution is saved
        adapter.save(contribution(betId));

        // then
        assertThat(adapter.existsByBetId(betId)).isTrue();
        assertThat(adapter.existsByBetId(UUID.randomUUID())).isFalse();
    }

    @Test
    void rejectsDuplicateBetId() {
        // given
        var betId = UUID.randomUUID();
        adapter.save(contribution(betId));
        repository.flush();

        // then
        assertThatThrownBy(() -> {
            adapter.save(contribution(betId));
            repository.flush();
        }).isInstanceOf(DataIntegrityViolationException.class);
    }
}
