package com.sporty.group.jackpot.adapters.jackpot.jpa.entity;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.sporty.group.jackpot.jackpot.model.contribution.FixedContributionConfig;
import com.sporty.group.jackpot.jackpot.model.contribution.VariableContributionConfig;

/**
 * Jackson mix-in that adds polymorphic type info to the domain {@code ContributionConfig} for JSON
 * persistence, without putting Jackson annotations on the (pure) domain types. Adding a new strategy
 * = add a new {@code @JsonSubTypes.Type} entry here.
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = FixedContributionConfig.class, name = "FIXED"),
        @JsonSubTypes.Type(value = VariableContributionConfig.class, name = "VARIABLE")
})
public abstract class ContributionConfigMixin {
}
