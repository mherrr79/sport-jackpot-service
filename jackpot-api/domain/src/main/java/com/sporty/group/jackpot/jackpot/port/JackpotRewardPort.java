package com.sporty.group.jackpot.jackpot.port;

import com.sporty.group.jackpot.jackpot.model.JackpotReward;

import java.util.List;
import java.util.UUID;

/**
 * Outbound port for persisting and querying jackpot rewards.
 */
public interface JackpotRewardPort {

    JackpotReward save(JackpotReward reward);

    /**
     * Returns a page (slice) of rewards awarded for the given jackpot.
     */
    List<JackpotReward> findByJackpotId(UUID jackpotId, int page, int size);
}
