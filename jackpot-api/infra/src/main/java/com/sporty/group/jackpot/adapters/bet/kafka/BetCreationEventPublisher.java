package com.sporty.group.jackpot.adapters.bet.kafka;

import com.sporty.group.common.exceptions.SportyBackendProcessingException;
import com.sporty.group.jackpot.bet.model.Bet;
import com.sporty.group.jackpot.bet.port.BetCreationEventPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * Publishes a bet to the {@code jackpot-bets} topic synchronously. If the broker cannot accept the record the failure is propagated to the
 * caller (as a {@link SportyBackendProcessingException}).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BetCreationEventPublisher implements BetCreationEventPort {

    public static final String TOPIC = "jackpot-bets";
    private static final long SEND_TIMEOUT_SECONDS = 10;

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Override
    public void publish(Bet bet) {
        log.info("Publishing bet {} to topic '{}'", bet.betId(), TOPIC);
        try {
            SendResult<String, Object> result = kafkaTemplate
                    .send(TOPIC, bet.jackpotId().toString(), bet)
                    .get(SEND_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            log.info("Published bet {} to {}", bet.betId(), result.getRecordMetadata());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new SportyBackendProcessingException("Interrupted while publishing bet " + bet.betId(), ex);
        } catch (ExecutionException | TimeoutException ex) {
            throw new SportyBackendProcessingException(
                    "Failed to publish bet " + bet.betId() + " to topic '" + TOPIC + "'", ex);
        }
    }
}
