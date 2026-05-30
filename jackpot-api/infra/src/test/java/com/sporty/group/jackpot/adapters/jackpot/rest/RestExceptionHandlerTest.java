package com.sporty.group.jackpot.adapters.jackpot.rest;

import com.sporty.group.common.exceptions.SportyBackendNotFoundException;
import com.sporty.group.common.infra.rest.RestExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RestExceptionHandlerTest {

    @Test
    void invalidBodyReturns400WithFieldErrors() throws Exception {
        // given
        MockMvc mockMvc = MockMvcBuilders
                .standaloneSetup(new RewardController())
                .setControllerAdvice(new RestExceptionHandler())
                .build();

        // then
        mockMvc.perform(post("/api/v1/reward/evaluate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.successful").value(false))
                .andExpect(jsonPath("$.errors.betId").exists())
                .andExpect(jsonPath("$.errors.userId").exists())
                .andExpect(jsonPath("$.errors.jackpotId").exists());
    }

    @Test
    void notFoundReturns404WithMessage() throws Exception {
        MockMvc mockMvc = MockMvcBuilders
                .standaloneSetup(new ThrowingController())
                .setControllerAdvice(new RestExceptionHandler())
                .build();

        mockMvc.perform(get("/boom"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.successful").value(false))
                .andExpect(jsonPath("$.errors.message").value("Jackpot 123 not found."));
    }

    @RestController
    static class ThrowingController {
        @GetMapping("/boom")
        public String boom() {
            throw new SportyBackendNotFoundException("Jackpot 123 not found.");
        }
    }
}
