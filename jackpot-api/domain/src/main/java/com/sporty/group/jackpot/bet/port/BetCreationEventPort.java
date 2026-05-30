package com.sporty.group.jackpot.bet.port;

import com.sporty.group.jackpot.bet.model.Bet;

/**
 * Outbound port for publishing a bet to the messaging system.
 * Implemented by an infrastructure adapter (e.g. Kafka).
 */
public interface BetCreationEventPort {
    void publish(Bet bet);
}
