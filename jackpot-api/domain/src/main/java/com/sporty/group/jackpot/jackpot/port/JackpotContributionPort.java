package com.sporty.group.jackpot.jackpot.port;

import com.sporty.group.jackpot.jackpot.model.JackpotContribution;

import java.util.List;
import java.util.UUID;

/**
 * Outbound port for jackpot contribution operations.
 */
public interface JackpotContributionPort {
    JackpotContribution save(JackpotContribution contribution);

    /**
     * Whether a contribution already exists for the given bet.
     */
    boolean existsByBetId(UUID betId);

    /**
     * Returns a page (slice) of contributions made to the given jackpot.
     */
    List<JackpotContribution> findByJackpotId(UUID jackpotId, int page, int size);
}
