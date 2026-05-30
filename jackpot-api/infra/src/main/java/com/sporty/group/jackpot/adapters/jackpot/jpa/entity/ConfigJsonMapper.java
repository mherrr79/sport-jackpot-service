package com.sporty.group.jackpot.adapters.jackpot.jpa.entity;

import com.sporty.group.jackpot.jackpot.model.contribution.ContributionConfig;
import com.sporty.group.jackpot.jackpot.model.reward.RewardConfig;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

/**
 * Shared Jackson mapper for persisting the polymorphic contribution/reward configs as JSON. The
 * subtype knowledge lives in the mix-ins, so the domain stays Jackson-free.
 */
final class ConfigJsonMapper {

    static final ObjectMapper MAPPER = JsonMapper.builder()
            .addMixIn(ContributionConfig.class, ContributionConfigMixin.class)
            .addMixIn(RewardConfig.class, RewardConfigMixin.class)
            .build();

    private ConfigJsonMapper() {
    }
}
