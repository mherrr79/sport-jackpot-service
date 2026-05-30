package com.sporty.group.jackpot.jackpot;

import com.sporty.group.common.annotations.DomainComponent;
import com.sporty.group.common.exceptions.ErrorRegistry;
import com.sporty.group.common.exceptions.SportyBackendNotFoundException;
import com.sporty.group.common.usecase.ObservableUseCasePublisher;
import com.sporty.group.common.usecase.UseCaseHandler;
import com.sporty.group.common.utils.DateTimeProvider;
import com.sporty.group.jackpot.jackpot.model.Jackpot;
import com.sporty.group.jackpot.jackpot.model.JackpotReward;
import com.sporty.group.jackpot.jackpot.port.JackpotPort;
import com.sporty.group.jackpot.jackpot.port.JackpotRewardPort;
import com.sporty.group.jackpot.jackpot.port.RandomGenerator;
import com.sporty.group.jackpot.jackpot.usecase.EvaluateReward;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;

@Slf4j
@DomainComponent
public class EvaluateRewardHandler extends ObservableUseCasePublisher implements UseCaseHandler<JackpotReward, EvaluateReward> {
    private final JackpotPort jackpotPort;
    private final JackpotRewardPort rewardPort;
    private final RandomGenerator randomGenerator;

    public EvaluateRewardHandler(JackpotPort jackpotPort,
                                 JackpotRewardPort rewardPort,
                                 RandomGenerator randomGenerator) {
        this.jackpotPort = jackpotPort;
        this.rewardPort = rewardPort;
        this.randomGenerator = randomGenerator;
        register(EvaluateReward.class, this);
    }

    /**
     * @return the awarded {@link JackpotReward}, or {@code null} if the bet did not win.
     */
    @Override
    public JackpotReward handle(EvaluateReward useCase) {
        Jackpot jackpot = jackpotPort.findById(useCase.jackpotId())
                .orElseThrow(() -> new SportyBackendNotFoundException(
                        String.format(ErrorRegistry.JACKPOT_NOT_FOUND_BY_ID, useCase.jackpotId())));

        JackpotReward reward = jackpot.evaluateReward(
                useCase.betId(),
                useCase.userId(),
                randomGenerator.nextDouble(),
                DateTimeProvider.now());

        if (reward == null) {
            log.info("Bet {} did not win jackpot {}", useCase.betId(), useCase.jackpotId());
            return null;
        }

        jackpotPort.save(jackpot);
        rewardPort.save(reward);
        log.info("Bet {} won jackpot {} reward of {} (pool reset to {})",
                useCase.betId(), useCase.jackpotId(), reward.rewardAmount(), jackpot.getCurrentPoolValue());

        return reward;
    }
}
