package com.sporty.group.jackpot.bet;

import com.sporty.group.common.annotations.DomainComponent;
import com.sporty.group.common.usecase.ObservableUseCasePublisher;
import com.sporty.group.common.usecase.UseCaseHandler;
import com.sporty.group.jackpot.bet.model.Bet;
import com.sporty.group.jackpot.bet.port.BetCreationEventPort;
import com.sporty.group.jackpot.bet.usecase.CreateBet;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@DomainComponent
public class CreateBetHandler extends ObservableUseCasePublisher implements UseCaseHandler<Bet, CreateBet> {

    private final BetCreationEventPort betCreationEventPort;

    public CreateBetHandler(BetCreationEventPort betCreationEventPort) {
        this.betCreationEventPort = betCreationEventPort;
        register(CreateBet.class, this);
    }

    @Override
    public Bet handle(CreateBet useCase) {
        var bet = new Bet(useCase.betId(), useCase.userId(), useCase.jackpotId(), useCase.amount());
        log.info("Publishing bet {}", bet.betId());
        betCreationEventPort.publish(bet);
        return bet;
    }
}
