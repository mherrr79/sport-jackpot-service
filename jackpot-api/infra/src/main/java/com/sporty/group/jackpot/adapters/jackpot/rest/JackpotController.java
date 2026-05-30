package com.sporty.group.jackpot.adapters.jackpot.rest;

import com.sporty.group.common.infra.rest.BaseController;
import com.sporty.group.common.infra.rest.Page;
import com.sporty.group.common.infra.rest.Response;
import com.sporty.group.jackpot.adapters.jackpot.rest.dto.CreateJackpotRequest;
import com.sporty.group.jackpot.adapters.jackpot.rest.dto.JackpotContributionResponse;
import com.sporty.group.jackpot.adapters.jackpot.rest.dto.JackpotResponse;
import com.sporty.group.jackpot.adapters.jackpot.rest.dto.JackpotRewardResponse;
import com.sporty.group.jackpot.jackpot.model.Jackpot;
import com.sporty.group.jackpot.jackpot.model.JackpotContribution;
import com.sporty.group.jackpot.jackpot.model.JackpotReward;
import com.sporty.group.jackpot.jackpot.usecase.GetJackpot;
import com.sporty.group.jackpot.jackpot.usecase.ListJackpotContributions;
import com.sporty.group.jackpot.jackpot.usecase.ListJackpotRewards;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@Slf4j
@Validated
@RestController
@RequestMapping("/api/v1/jackpot")
@Tag(name = "Jackpots", description = "Create and query jackpots, contributions, and rewards")
public class JackpotController extends BaseController {

    @PostMapping
    @Operation(summary = "Create a jackpot", description = "Creates a jackpot with its contribution and reward configuration.")
    public Response<JackpotResponse> create(@Valid @RequestBody CreateJackpotRequest request) {
        Jackpot jackpot = publish(Jackpot.class, request.toUseCase());
        return response(JackpotResponse.from(jackpot));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a jackpot by id")
    public Response<JackpotResponse> get(@PathVariable UUID id) {
        Jackpot jackpot = publish(Jackpot.class, new GetJackpot(id));
        return response(JackpotResponse.from(jackpot));
    }

    @GetMapping("/{id}/contributions")
    @Operation(summary = "List a jackpot's contributions")
    @SuppressWarnings("unchecked")
    public Response<Page<JackpotContributionResponse>> contributions(
            @PathVariable UUID id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        List<JackpotContribution> result = publish(List.class, new ListJackpotContributions(id, page, size));
        var items = result.stream()
                .map(JackpotContributionResponse::from)
                .toList();
        return response(items, page, size, (long) items.size());
    }

    @GetMapping("/{id}/rewards")
    @Operation(summary = "List a jackpot's rewards")
    @SuppressWarnings("unchecked")
    public Response<Page<JackpotRewardResponse>> rewards(
            @PathVariable UUID id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        List<JackpotReward> result = publish(List.class, new ListJackpotRewards(id, page, size));
        var items = result.stream()
                .map(JackpotRewardResponse::from)
                .toList();
        return response(items, page, size, (long) items.size());
    }
}
