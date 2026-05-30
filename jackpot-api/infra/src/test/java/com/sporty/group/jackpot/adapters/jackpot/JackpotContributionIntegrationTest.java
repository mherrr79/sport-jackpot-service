package com.sporty.group.jackpot.adapters.jackpot;

import com.sporty.group.jackpot.adapters.jackpot.jpa.JackpotPersistenceAdapter;
import com.sporty.group.jackpot.adapters.jackpot.jpa.repository.JackpotContributionJpaRepository;
import com.sporty.group.jackpot.adapters.jackpot.kafka.BetRegisteredEvent;
import com.sporty.group.jackpot.adapters.jackpot.kafka.BetToJackpotContributionConsumer;
import com.sporty.group.jackpot.jackpot.model.Jackpot;
import com.sporty.group.jackpot.jackpot.model.contribution.FixedContributionConfig;
import com.sporty.group.jackpot.jackpot.model.reward.FixedRewardConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.TestPropertySource;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@EmbeddedKafka(partitions = 1, topics = BetToJackpotContributionConsumer.TOPIC)
@TestPropertySource(properties = "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}")
class JackpotContributionIntegrationTest {

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;
    @Autowired
    private JackpotPersistenceAdapter jackpotPersistenceAdapter;
    @Autowired
    private JackpotContributionJpaRepository contributionRepository;

    @Test
    void consumesABetAndContributesToTheMatchingJackpot() {
        // given
        var jackpotId = UUID.randomUUID();
        jackpotPersistenceAdapter.save(Jackpot.builder()
                .id(jackpotId)
                .initialPoolValue(new BigDecimal("1000.00"))
                .poolLimit(new BigDecimal("5000.00"))
                .contributionConfig(new FixedContributionConfig(new BigDecimal("0.10")))
                .rewardConfig(new FixedRewardConfig(new BigDecimal("0.01")))
                .currentPoolValue(new BigDecimal("1000.00"))
                .build());

        // when
        var betId = UUID.randomUUID();
        kafkaTemplate.send(BetToJackpotContributionConsumer.TOPIC, jackpotId.toString(),
                           new BetRegisteredEvent(betId, UUID.randomUUID(), jackpotId, new BigDecimal("200.00")));

        // then
        await().atMost(Duration.ofSeconds(20)).untilAsserted(() -> {
            assertThat(contributionRepository.count()).isEqualTo(1);
            assertThat(jackpotPersistenceAdapter.findById(jackpotId).orElseThrow().getCurrentPoolValue())
                    .isEqualByComparingTo("1020.00"); // 1000 + 10% of 200
        });
    }
}
