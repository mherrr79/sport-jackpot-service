package com.sporty.group.jackpot.adapters.jackpot;

import com.sporty.group.jackpot.adapters.jackpot.kafka.BetToJackpotContributionConsumer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.params.provider.Arguments.arguments;

/**
 * End-to-end REST tests: jackpot creation for every contribution/reward strategy combination
 * (exercising the polymorphic request deserialization and the JSON config converters/mixins on the
 * way to and from the in-memory DB), plus the error-handling paths surfaced by {@code RestExceptionHandler}.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@EmbeddedKafka(partitions = 1, topics = BetToJackpotContributionConsumer.TOPIC)
@TestPropertySource(properties = "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}")
class JackpotApiWebIntegrationTest {

    private static final String FIXED_CONTRIBUTION = "{\"type\":\"FIXED\",\"percentage\":0.05}";
    private static final String VARIABLE_CONTRIBUTION =
            "{\"type\":\"VARIABLE\",\"initialPercentage\":0.10,\"decreaseRate\":0.001}";
    private static final String FIXED_REWARD = "{\"type\":\"FIXED\",\"chance\":0.01}";
    private static final String VARIABLE_REWARD = "{\"type\":\"VARIABLE\",\"initialChance\":0.01,\"increaseRate\":0.0001}";

    @LocalServerPort
    private int port;

    private RestTestClient client;

    @BeforeEach
    void setUp() {
        client = RestTestClient.bindToServer().baseUrl("http://localhost:" + port).build();
    }

    static Stream<Arguments> configCombinations() {
        return Stream.of(
                arguments("fixed contribution + fixed reward",
                        FIXED_CONTRIBUTION, FIXED_REWARD, "FixedContributionConfig", "FixedRewardConfig"),
                arguments("fixed contribution + variable reward",
                        FIXED_CONTRIBUTION, VARIABLE_REWARD, "FixedContributionConfig", "VariableRewardConfig"),
                arguments("variable contribution + fixed reward",
                        VARIABLE_CONTRIBUTION, FIXED_REWARD, "VariableContributionConfig", "FixedRewardConfig"),
                arguments("variable contribution + variable reward",
                        VARIABLE_CONTRIBUTION, VARIABLE_REWARD, "VariableContributionConfig", "VariableRewardConfig"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("configCombinations")
    void createsAndReadsBackJackpotForEachConfigCombination(String name, String contribution, String reward,
                                                            String expectedContributionType, String expectedRewardType) {
        // given
        UUID id = UUID.randomUUID();
        String body = ("{\"id\":\"%s\",\"initialPoolValue\":1000.00,\"poolLimit\":5000.00,"
                + "\"contribution\":%s,\"reward\":%s}").formatted(id, contribution, reward);

        // when
        client.post().uri("/api/v1/jackpot")
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.successful").isEqualTo(true)
                .jsonPath("$.payload.contributionType").isEqualTo(expectedContributionType)
                .jsonPath("$.payload.rewardType").isEqualTo(expectedRewardType);

        // then
        client.get().uri("/api/v1/jackpot/{id}", id)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.successful").isEqualTo(true)
                .jsonPath("$.payload.contributionType").isEqualTo(expectedContributionType)
                .jsonPath("$.payload.rewardType").isEqualTo(expectedRewardType)
                .jsonPath("$.payload.currentPoolValue").exists();
    }

    @Test
    void rejectsMissingRequiredFieldWith400AndFieldErrors() {
        // given
        String body = "{\"initialPoolValue\":1000.00,"
                + "\"contribution\":" + FIXED_CONTRIBUTION + ",\"reward\":" + FIXED_REWARD + "}";

        // then
        client.post().uri("/api/v1/jackpot")
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.successful").isEqualTo(false)
                .jsonPath("$.errors.poolLimit").exists();
    }

    @Test
    void rejectsUnknownConfigTypeWith400() {
        // given
        String body = "{\"initialPoolValue\":1000.00,\"poolLimit\":5000.00,"
                + "\"contribution\":{\"type\":\"BOGUS\",\"percentage\":0.05},\"reward\":" + FIXED_REWARD + "}";

        // then
        client.post().uri("/api/v1/jackpot")
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.successful").isEqualTo(false);
    }

    @Test
    void rejectsOutOfRangeContributionPercentageWith400() {
        // given
        String body = "{\"initialPoolValue\":1000.00,\"poolLimit\":5000.00,"
                + "\"contribution\":{\"type\":\"FIXED\",\"percentage\":1.5},\"reward\":" + FIXED_REWARD + "}";

        // then
        client.post().uri("/api/v1/jackpot")
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.successful").isEqualTo(false);
    }

    @Test
    void getUnknownJackpotReturns404() {
        client.get().uri("/api/v1/jackpot/{id}", UUID.randomUUID())
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.successful").isEqualTo(false);
    }

    @Test
    void evaluateRewardForUnknownJackpotReturns404() {
        // given
        String body = "{\"betId\":\"%s\",\"userId\":\"%s\",\"jackpotId\":\"%s\"}"
                .formatted(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID());

        // then
        client.post().uri("/api/v1/reward/evaluate")
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.successful").isEqualTo(false);
    }
}
