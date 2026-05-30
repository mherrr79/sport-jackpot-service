package com.sporty.group.jackpot.jackpot;

import com.sporty.group.common.annotations.DomainComponent;
import com.sporty.group.common.usecase.ObservableUseCasePublisher;
import com.sporty.group.common.usecase.UseCaseHandler;
import com.sporty.group.jackpot.jackpot.model.JackpotReward;
import com.sporty.group.jackpot.jackpot.port.JackpotRewardPort;
import com.sporty.group.jackpot.jackpot.usecase.ListJackpotRewards;

import java.util.List;

@DomainComponent
public class ListJackpotRewardsHandler
        extends ObservableUseCasePublisher
        implements UseCaseHandler<List<JackpotReward>, ListJackpotRewards> {

    private final JackpotRewardPort rewardPort;

    public ListJackpotRewardsHandler(JackpotRewardPort rewardPort) {
        this.rewardPort = rewardPort;
        register(ListJackpotRewards.class, this);
    }

    @Override
    public List<JackpotReward> handle(ListJackpotRewards useCase) {
        return rewardPort.findByJackpotId(useCase.jackpotId(), useCase.page(), useCase.size());
    }
}
