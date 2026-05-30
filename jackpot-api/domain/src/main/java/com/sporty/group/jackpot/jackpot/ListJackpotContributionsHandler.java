package com.sporty.group.jackpot.jackpot;

import com.sporty.group.common.annotations.DomainComponent;
import com.sporty.group.common.usecase.ObservableUseCasePublisher;
import com.sporty.group.common.usecase.UseCaseHandler;
import com.sporty.group.jackpot.jackpot.model.JackpotContribution;
import com.sporty.group.jackpot.jackpot.port.JackpotContributionPort;
import com.sporty.group.jackpot.jackpot.usecase.ListJackpotContributions;

import java.util.List;

@DomainComponent
public class ListJackpotContributionsHandler
        extends ObservableUseCasePublisher
        implements UseCaseHandler<List<JackpotContribution>, ListJackpotContributions> {

    private final JackpotContributionPort contributionPort;

    public ListJackpotContributionsHandler(JackpotContributionPort contributionPort) {
        this.contributionPort = contributionPort;
        register(ListJackpotContributions.class, this);
    }

    @Override
    public List<JackpotContribution> handle(ListJackpotContributions useCase) {
        return contributionPort.findByJackpotId(useCase.jackpotId(), useCase.page(), useCase.size());
    }
}
