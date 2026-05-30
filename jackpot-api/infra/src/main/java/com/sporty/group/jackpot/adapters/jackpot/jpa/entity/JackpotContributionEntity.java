package com.sporty.group.jackpot.adapters.jackpot.jpa.entity;

import com.sporty.group.jackpot.jackpot.model.JackpotContribution;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Persistence representation of a single jackpot contribution (one per processed bet).
 */
@Entity
@Table(name = "jackpot_contributions",
       uniqueConstraints = @UniqueConstraint(name = "uk_contribution_bet", columnNames = "betId"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class JackpotContributionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private UUID betId;
    private UUID userId;
    private UUID jackpotId;
    private BigDecimal stakeAmount;
    private BigDecimal contributionAmount;
    private BigDecimal currentJackpotAmount;
    private Instant createdAt;

    public JackpotContribution toModel() {
        return new JackpotContribution(
            getBetId(),
            getUserId(),
            getJackpotId(),
            getStakeAmount(),
            getContributionAmount(),
            getCurrentJackpotAmount(),
            getCreatedAt());
    }
}
