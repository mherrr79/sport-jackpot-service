package com.sporty.group.jackpot.adapters.jackpot.jpa.entity;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.sporty.group.jackpot.jackpot.model.reward.FixedRewardConfig;
import com.sporty.group.jackpot.jackpot.model.reward.VariableRewardConfig;

/**
 * Jackson mix-in that adds polymorphic type info to the domain {@code RewardConfig} for JSON
 * persistence, keeping the domain types free of Jackson annotations.
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = FixedRewardConfig.class, name = "FIXED"),
        @JsonSubTypes.Type(value = VariableRewardConfig.class, name = "VARIABLE")
})
public abstract class RewardConfigMixin {
}
