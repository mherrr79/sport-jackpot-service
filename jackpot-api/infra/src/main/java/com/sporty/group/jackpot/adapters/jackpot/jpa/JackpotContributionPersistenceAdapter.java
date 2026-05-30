package com.sporty.group.jackpot.adapters.jackpot.jpa;

import com.sporty.group.jackpot.adapters.jackpot.jpa.entity.JackpotContributionEntity;
import com.sporty.group.jackpot.adapters.jackpot.jpa.repository.JackpotContributionJpaRepository;
import com.sporty.group.jackpot.jackpot.model.JackpotContribution;
import com.sporty.group.jackpot.jackpot.port.JackpotContributionPort;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class JackpotContributionPersistenceAdapter implements JackpotContributionPort {

    private final JackpotContributionJpaRepository repository;

    @Override
    public JackpotContribution save(JackpotContribution contribution) {
        return repository.save(toEntity(contribution)).toModel();
    }

    @Override
    public boolean existsByBetId(UUID betId) {
        return repository.existsByBetId(betId);
    }

    @Override
    public List<JackpotContribution> findByJackpotId(UUID jackpotId, int page, int size) {
        return repository.findByJackpotId(jackpotId, PageRequest.of(page, size))
                .getContent().stream()
                .map(JackpotContributionEntity::toModel)
                .toList();
    }

    private static JackpotContributionEntity toEntity(JackpotContribution contribution) {
        var entity = new JackpotContributionEntity();
        entity.setBetId(contribution.betId());
        entity.setUserId(contribution.userId());
        entity.setJackpotId(contribution.jackpotId());
        entity.setStakeAmount(contribution.stakeAmount());
        entity.setContributionAmount(contribution.contributionAmount());
        entity.setCurrentJackpotAmount(contribution.currentJackpotAmount());
        entity.setCreatedAt(contribution.createdAt());
        return entity;
    }
}
