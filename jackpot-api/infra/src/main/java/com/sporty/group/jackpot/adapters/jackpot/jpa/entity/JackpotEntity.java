package com.sporty.group.jackpot.adapters.jackpot.jpa.entity;

import com.sporty.group.jackpot.jackpot.model.Jackpot;
import com.sporty.group.jackpot.jackpot.model.contribution.ContributionConfig;
import com.sporty.group.jackpot.jackpot.model.reward.RewardConfig;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Persistence representation of a jackpot. The polymorphic contribution and reward strategies are
 * stored as JSON via {@link ContributionConfigConverter} / {@link RewardConfigConverter}, so adding a
 * new strategy needs no schema or mapping change.
 */
@Entity
@Table(name = "jackpots")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class JackpotEntity {

    @Id
    private UUID id;
    private BigDecimal initialPoolValue;
    private BigDecimal poolLimit;
    private BigDecimal currentPoolValue;

    @Convert(converter = ContributionConfigConverter.class)
    @Column(length = 1024, nullable = false)
    private ContributionConfig contributionConfig;

    @Convert(converter = RewardConfigConverter.class)
    @Column(length = 1024, nullable = false)
    private RewardConfig rewardConfig;

    /** Optimistic-lock guard so concurrent reward evaluations can't double-pay the same pool. */
    @Version
    private Long version;

    public Jackpot toModel() {
        return new Jackpot(id, initialPoolValue, poolLimit, contributionConfig, rewardConfig, currentPoolValue, version);
    }
}
