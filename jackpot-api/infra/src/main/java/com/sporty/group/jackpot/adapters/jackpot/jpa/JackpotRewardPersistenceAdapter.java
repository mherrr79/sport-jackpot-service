package com.sporty.group.jackpot.adapters.jackpot.jpa;

import com.sporty.group.jackpot.adapters.jackpot.jpa.entity.JackpotRewardEntity;
import com.sporty.group.jackpot.adapters.jackpot.jpa.repository.JackpotRewardJpaRepository;
import com.sporty.group.jackpot.jackpot.model.JackpotReward;
import com.sporty.group.jackpot.jackpot.port.JackpotRewardPort;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class JackpotRewardPersistenceAdapter implements JackpotRewardPort {

    private final JackpotRewardJpaRepository repository;

    @Override
    public JackpotReward save(JackpotReward reward) {
        return repository.save(toEntity(reward)).toModel();
    }

    @Override
    public List<JackpotReward> findByJackpotId(UUID jackpotId, int page, int size) {
        return repository.findByJackpotId(jackpotId, PageRequest.of(page, size))
                .getContent().stream()
                .map(JackpotRewardEntity::toModel)
                .toList();
    }

    private static JackpotRewardEntity toEntity(JackpotReward reward) {
        var entity = new JackpotRewardEntity();
        entity.setBetId(reward.betId());
        entity.setUserId(reward.userId());
        entity.setJackpotId(reward.jackpotId());
        entity.setRewardAmount(reward.rewardAmount());
        entity.setCreatedAt(reward.createdAt());
        return entity;
    }
}
