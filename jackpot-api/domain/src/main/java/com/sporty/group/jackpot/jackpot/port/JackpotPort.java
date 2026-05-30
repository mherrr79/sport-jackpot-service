package com.sporty.group.jackpot.jackpot.port;

import com.sporty.group.jackpot.jackpot.model.Jackpot;

import java.util.Optional;
import java.util.UUID;

/**
 * Outbound port for loading and storing jackpots.
 */
public interface JackpotPort {

    Optional<Jackpot> findById(UUID jackpotId);

    Jackpot save(Jackpot jackpot);
}
