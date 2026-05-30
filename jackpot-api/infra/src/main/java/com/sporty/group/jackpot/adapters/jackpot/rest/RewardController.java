package com.sporty.group.jackpot.adapters.jackpot.rest;

import com.sporty.group.common.infra.rest.BaseController;
import com.sporty.group.common.infra.rest.Response;
import com.sporty.group.jackpot.adapters.jackpot.rest.dto.EvaluateRewardRequest;
import com.sporty.group.jackpot.adapters.jackpot.rest.dto.RewardResponse;
import com.sporty.group.jackpot.jackpot.model.JackpotReward;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@RestController
@RequestMapping("/api/v1/reward")
@Tag(name = "Rewards", description = "Evaluate whether a bet wins the jackpot reward")
public class RewardController extends BaseController {

    /**
     * Evaluates whether a contributing bet wins the jackpot reward. Transactional so that the
     * decide → award → reset sequence is atomic; combined with the jackpot's optimistic-lock version
     * this prevents two concurrent evaluations from paying out the same pool twice.
     */
    @Transactional
    @PostMapping("/evaluate")
    @Operation(summary = "Evaluate a bet for the jackpot reward",
            description = "Rolls against the jackpot's reward chance; on a win awards the pool and resets it.")
    public Response<RewardResponse> evaluate(@Valid @RequestBody EvaluateRewardRequest request) {
        JackpotReward reward = publish(JackpotReward.class, request.toUseCase());
        return response(RewardResponse.from(request, reward));
    }
}
