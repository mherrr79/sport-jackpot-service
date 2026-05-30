package com.sporty.group.jackpot.adapters.bet.rest;

import com.sporty.group.common.infra.rest.BaseController;
import com.sporty.group.common.infra.rest.Response;
import com.sporty.group.jackpot.adapters.bet.rest.dto.BetRequest;
import com.sporty.group.jackpot.adapters.bet.rest.dto.BetResponse;
import com.sporty.group.jackpot.bet.model.Bet;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@RestController
@RequestMapping("/api/v1/bet")
@Tag(name = "Bets", description = "Publish bets to the jackpot-bets topic")
public class BetController extends BaseController {

    @PostMapping
    @Operation(summary = "Publish a bet", description = "Publishes a bet to Kafka for jackpot contribution.")
    public Response<BetResponse> publishBet(@Valid @RequestBody BetRequest request) {
        Bet bet = publish(Bet.class, request.toUseCase());
        return response(BetResponse.from(bet));
    }
}
