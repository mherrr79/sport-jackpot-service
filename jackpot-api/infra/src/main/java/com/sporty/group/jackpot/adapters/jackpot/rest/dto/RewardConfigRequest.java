package com.sporty.group.jackpot.adapters.jackpot.rest.dto;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.sporty.group.jackpot.jackpot.model.reward.RewardConfig;

/**
 * Polymorphic request model for a jackpot's reward configuration. The {@code type} discriminator
 * selects the concrete strategy; new strategies are added by introducing a new subtype here and a
 * matching domain {@link RewardConfig} implementation.
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = FixedRewardConfigRequest.class, name = "FIXED"),
        @JsonSubTypes.Type(value = VariableRewardConfigRequest.class, name = "VARIABLE")
})
public sealed interface RewardConfigRequest
        permits FixedRewardConfigRequest, VariableRewardConfigRequest {

    RewardConfig toDomain();
}
