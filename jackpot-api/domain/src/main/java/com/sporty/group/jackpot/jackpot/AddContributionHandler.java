package com.sporty.group.jackpot.jackpot;

import com.sporty.group.common.annotations.DomainComponent;
import com.sporty.group.common.usecase.ObservableUseCasePublisher;
import com.sporty.group.common.usecase.UseCaseHandler;
import com.sporty.group.common.utils.DateTimeProvider;
import com.sporty.group.jackpot.jackpot.model.JackpotContribution;
import com.sporty.group.jackpot.jackpot.port.JackpotContributionPort;
import com.sporty.group.jackpot.jackpot.port.JackpotPort;
import com.sporty.group.jackpot.jackpot.usecase.AddContribution;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;

@Slf4j
@DomainComponent
public class AddContributionHandler extends ObservableUseCasePublisher implements UseCaseHandler<JackpotContribution, AddContribution> {
    private final JackpotPort jackpotPort;
    private final JackpotContributionPort contributionRepositoryPort;

    public AddContributionHandler(JackpotPort jackpotPort,
                                  JackpotContributionPort contributionRepositoryPort) {
        this.jackpotPort = jackpotPort;
        this.contributionRepositoryPort = contributionRepositoryPort;
        register(AddContribution.class, this);
    }

    @Override
    public JackpotContribution handle(AddContribution useCase) {
        if (contributionRepositoryPort.existsByBetId(useCase.betId())) {
            log.info("Bet {} already contributed, skipping (idempotent)", useCase.betId());
            return null;
        }
        return jackpotPort.findById(useCase.jackpotId())
                .map(jackpot -> {
                    var contribution = jackpot.addContribution(
                            useCase.betId(),
                            useCase.userId(),
                            useCase.amount(),
                            DateTimeProvider.now()
                    );
                    jackpotPort.save(jackpot);
                    contributionRepositoryPort.save(contribution);

                    log.info("Bet {} contributed {} to jackpot {} (pool now {})",
                            useCase.betId(), contribution.contributionAmount(),
                            useCase.jackpotId(), contribution.currentJackpotAmount());

                    return contribution;
                })
                .orElseGet(() -> {
                    log.info("No matching jackpot {} for bet {}, skipping contribution",
                            useCase.jackpotId(), useCase.betId());
                    return null;
                });
    }
}
