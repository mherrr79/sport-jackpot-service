package com.sporty.group.jackpot.adapters.jackpot.jpa.entity;

import com.sporty.group.jackpot.jackpot.model.reward.RewardConfig;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * Persists the polymorphic {@link RewardConfig} as a JSON string column.
 */
@Converter
public class RewardConfigConverter implements AttributeConverter<RewardConfig, String> {

    @Override
    public String convertToDatabaseColumn(RewardConfig attribute) {
        return attribute == null ? null : ConfigJsonMapper.MAPPER.writeValueAsString(attribute);
    }

    @Override
    public RewardConfig convertToEntityAttribute(String dbData) {
        return dbData == null ? null : ConfigJsonMapper.MAPPER.readValue(dbData, RewardConfig.class);
    }
}
