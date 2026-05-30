package com.sporty.group.jackpot.adapters.jackpot.kafka;

import com.sporty.group.common.usecase.BeanAwareUseCasePublisher;
import com.sporty.group.jackpot.jackpot.usecase.AddContribution;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Consumes bets from the {@code jackpot-bets} topic and triggers the contribution use case.
 * Extends {@link BeanAwareUseCasePublisher} to dispatch use cases through the shared registry.
 */
@Slf4j
@Component
public class BetToJackpotContributionConsumer extends BeanAwareUseCasePublisher {

    public static final String TOPIC = "jackpot-bets";

    @Transactional
    @KafkaListener(topics = TOPIC, groupId = "${spring.kafka.consumer.group-id}")
    public void onBet(BetRegisteredEvent betCreatedEvent) {
        log.info("Consumed bet {} from topic '{}'", betCreatedEvent.betId(), TOPIC);
        publish(new AddContribution(betCreatedEvent.betId(), betCreatedEvent.userId(), betCreatedEvent.jackpotId(), betCreatedEvent.amount()));
    }
}
