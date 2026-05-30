package com.sporty.group.jackpot.adapters.jackpot;

import com.sporty.group.jackpot.adapters.jackpot.kafka.BetToJackpotContributionConsumer;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.context.TestPropertySource;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@EmbeddedKafka(partitions = 1,
        topics = {BetToJackpotContributionConsumer.TOPIC, BetToJackpotContributionConsumer.TOPIC + ".DLT"})
@TestPropertySource(properties = "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}")
class ConsumerDeadLetterIntegrationTest {

    private static final String DLT = BetToJackpotContributionConsumer.TOPIC + ".DLT";

    @Autowired
    private EmbeddedKafkaBroker broker;

    @Test
    void routesPoisonMessageToDeadLetterTopic() {
        // given
        Map<String, Object> producerProps = KafkaTestUtils.producerProps(broker);
        producerProps.put("key.serializer", StringSerializer.class);
        producerProps.put("value.serializer", StringSerializer.class);
        try (Producer<String, String> producer =
                     new DefaultKafkaProducerFactory<String, String>(producerProps).createProducer()) {
            producer.send(new ProducerRecord<>(BetToJackpotContributionConsumer.TOPIC, "key", "not-a-valid-bet-event"));
            producer.flush();
        }

        // then — it is republished to the DLT (skipping retries, as it's non-retryable).
        Map<String, Object> consumerProps = KafkaTestUtils.consumerProps(broker, "dlt-test-group", true);
        consumerProps.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        consumerProps.put("key.deserializer", StringDeserializer.class);
        consumerProps.put("value.deserializer", StringDeserializer.class);
        try (Consumer<String, String> consumer =
                     new DefaultKafkaConsumerFactory<String, String>(consumerProps).createConsumer()) {
            consumer.subscribe(List.of(DLT));
            var records = KafkaTestUtils.getRecords(consumer, Duration.ofSeconds(20));
            assertThat(records.count()).isGreaterThanOrEqualTo(1);
        }
    }
}
