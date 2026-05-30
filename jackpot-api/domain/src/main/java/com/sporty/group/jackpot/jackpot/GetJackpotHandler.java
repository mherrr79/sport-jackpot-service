package com.sporty.group.jackpot.jackpot;

import com.sporty.group.common.annotations.DomainComponent;
import com.sporty.group.common.exceptions.ErrorRegistry;
import com.sporty.group.common.exceptions.SportyBackendNotFoundException;
import com.sporty.group.common.usecase.ObservableUseCasePublisher;
import com.sporty.group.common.usecase.UseCaseHandler;
import com.sporty.group.jackpot.jackpot.model.Jackpot;
import com.sporty.group.jackpot.jackpot.port.JackpotPort;
import com.sporty.group.jackpot.jackpot.usecase.GetJackpot;

@DomainComponent
public class GetJackpotHandler extends ObservableUseCasePublisher implements UseCaseHandler<Jackpot, GetJackpot> {

    private final JackpotPort jackpotPort;

    public GetJackpotHandler(JackpotPort jackpotPort) {
        this.jackpotPort = jackpotPort;
        register(GetJackpot.class, this);
    }

    @Override
    public Jackpot handle(GetJackpot useCase) {
        return jackpotPort.findById(useCase.id())
                .orElseThrow(() -> new SportyBackendNotFoundException(
                        String.format(ErrorRegistry.JACKPOT_NOT_FOUND_BY_ID, useCase.id())));
    }
}
