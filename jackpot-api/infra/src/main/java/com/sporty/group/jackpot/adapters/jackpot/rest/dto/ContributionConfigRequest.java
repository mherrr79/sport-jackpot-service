package com.sporty.group.jackpot.adapters.jackpot.rest.dto;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.sporty.group.jackpot.jackpot.model.contribution.ContributionConfig;

/**
 * Polymorphic request model for a jackpot's contribution configuration. The {@code type} discriminator
 * selects the concrete strategy; new strategies are added by introducing a new subtype here and a
 * matching domain {@link ContributionConfig} implementation.
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = FixedContributionConfigRequest.class, name = "FIXED"),
        @JsonSubTypes.Type(value = VariableContributionConfigRequest.class, name = "VARIABLE")
})
public sealed interface ContributionConfigRequest
        permits FixedContributionConfigRequest, VariableContributionConfigRequest {

    ContributionConfig toDomain();
}
