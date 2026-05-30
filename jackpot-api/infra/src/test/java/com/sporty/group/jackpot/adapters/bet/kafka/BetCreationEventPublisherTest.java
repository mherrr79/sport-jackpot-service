package com.sporty.group.jackpot.adapters.bet.kafka;

import com.sporty.group.common.exceptions.SportyBackendProcessingException;
import com.sporty.group.jackpot.bet.model.Bet;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SuppressWarnings("unchecked")
class BetCreationEventPublisherTest {

    private final KafkaTemplate<String, Object> kafkaTemplate = mock(KafkaTemplate.class);
    private final BetCreationEventPublisher publisher = new BetCreationEventPublisher(kafkaTemplate);

    private static Bet testBet() {
        return new Bet(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), new BigDecimal("10.00"));
    }

    @Test
    void publishesKeyedByJackpotId() {
        // given
        var bet = testBet();
        var result = mock(SendResult.class);

        // when
        when(result.getRecordMetadata()).thenReturn(mock(RecordMetadata.class));
        when(kafkaTemplate.send(eq(BetCreationEventPublisher.TOPIC), anyString(), any()))
                .thenReturn(CompletableFuture.completedFuture(result));

        // then
        assertThatCode(() -> publisher.publish(bet)).doesNotThrowAnyException();
        verify(kafkaTemplate).send(BetCreationEventPublisher.TOPIC, bet.jackpotId().toString(), bet);
    }

    @Test
    void propagatesPublishFailureInsteadOfSwallowingIt() {
        // given
        var bet = testBet();

        // when
        when(kafkaTemplate.send(eq(BetCreationEventPublisher.TOPIC), anyString(), any()))
                .thenReturn(CompletableFuture.failedFuture(new RuntimeException("broker unavailable")));

        // then
        assertThatThrownBy(() -> publisher.publish(bet))
                .isInstanceOf(SportyBackendProcessingException.class)
                .hasMessageContaining(bet.betId().toString());
    }
}
