package com.sporty.group.jackpot.adapters.jackpot.kafka;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Wire representation of a bet consumed from the {@code jackpot-bets} topic. Kept separate from the
 * {@code bet} aggregate so the jackpot side owns its own view of the incoming message.
 */
public record BetRegisteredEvent(UUID betId, UUID userId, UUID jackpotId, BigDecimal amount) {
}
