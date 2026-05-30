package com.sporty.group.jackpot.jackpot;

import com.sporty.group.common.annotations.DomainComponent;
import com.sporty.group.common.usecase.ObservableUseCasePublisher;
import com.sporty.group.common.usecase.UseCaseHandler;
import com.sporty.group.jackpot.jackpot.model.Jackpot;
import com.sporty.group.jackpot.jackpot.port.JackpotPort;
import com.sporty.group.jackpot.jackpot.usecase.CreateJackpot;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@DomainComponent
public class CreateJackpotHandler extends ObservableUseCasePublisher implements UseCaseHandler<Jackpot, CreateJackpot> {
    private final JackpotPort jackpotPort;

    public CreateJackpotHandler(JackpotPort jackpotPort) {
        this.jackpotPort = jackpotPort;
        register(CreateJackpot.class, this);
    }

    @Override
    public Jackpot handle(CreateJackpot useCase) {
        var jackpot = Jackpot.builder()
                .id(useCase.id())
                .initialPoolValue(useCase.initialPoolValue())
                .poolLimit(useCase.poolLimit())
                .contributionConfig(useCase.contributionConfig())
                .rewardConfig(useCase.rewardConfig())
                .currentPoolValue(useCase.initialPoolValue())
                .build();
        var saved = jackpotPort.save(jackpot);
        log.info("Created jackpot {} with initial pool {}", saved.getId(), saved.getInitialPoolValue());
        return saved;
    }
}
