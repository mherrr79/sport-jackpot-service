package com.sporty.group.jackpot.adapters.jackpot;

import com.sporty.group.jackpot.adapters.jackpot.kafka.BetToJackpotContributionConsumer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.client.RestTestClient;

/**
 * Verifies springdoc actually generates the OpenAPI document on this (Boot 4) stack — not just that
 * the context starts.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@EmbeddedKafka(partitions = 1, topics = BetToJackpotContributionConsumer.TOPIC)
@TestPropertySource(properties = "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}")
class OpenApiDocsIntegrationTest {

    @LocalServerPort
    private int port;

    private RestTestClient client;

    @BeforeEach
    void setUp() {
        client = RestTestClient.bindToServer().baseUrl("http://localhost:" + port).build();
    }

    @Test
    void servesOpenApiDocWithAllEndpoints() {
        client.get().uri("/v3/api-docs")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.info.title").isEqualTo("Jackpot API")
                .jsonPath("$.paths['/api/v1/bet']").exists()
                .jsonPath("$.paths['/api/v1/jackpot']").exists()
                .jsonPath("$.paths['/api/v1/reward/evaluate']").exists()
                .jsonPath("$.paths['/api/v1/jackpot/{id}/contributions']").exists();
    }
}
