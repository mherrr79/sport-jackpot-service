package com.sporty.group.jackpot.adapters.jackpot.jpa;

import com.sporty.group.jackpot.adapters.jackpot.jpa.entity.JackpotEntity;
import com.sporty.group.jackpot.adapters.jackpot.jpa.repository.JackpotJpaRepository;
import com.sporty.group.jackpot.jackpot.model.Jackpot;
import com.sporty.group.jackpot.jackpot.port.JackpotPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class JackpotPersistenceAdapter implements JackpotPort {

    private final JackpotJpaRepository repository;

    @Override
    public Optional<Jackpot> findById(UUID jackpotId) {
        return repository.findById(jackpotId).map(JackpotEntity::toModel);
    }

    @Override
    public Jackpot save(Jackpot jackpot) {
        return repository.save(toEntity(jackpot)).toModel();
    }

    private static JackpotEntity toEntity(Jackpot jackpot) {
        var entity = new JackpotEntity();
        entity.setId(jackpot.getId());
        entity.setVersion(jackpot.getVersion());
        entity.setInitialPoolValue(jackpot.getInitialPoolValue());
        entity.setPoolLimit(jackpot.getPoolLimit());
        entity.setCurrentPoolValue(jackpot.getCurrentPoolValue());
        entity.setContributionConfig(jackpot.getContributionConfig());
        entity.setRewardConfig(jackpot.getRewardConfig());
        return entity;
    }
}
