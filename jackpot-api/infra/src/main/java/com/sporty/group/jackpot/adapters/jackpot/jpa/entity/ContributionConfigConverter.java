package com.sporty.group.jackpot.adapters.jackpot.jpa.entity;

import com.sporty.group.jackpot.jackpot.model.contribution.ContributionConfig;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * Persists the polymorphic {@link ContributionConfig} as a JSON string column.
 */
@Converter
public class ContributionConfigConverter implements AttributeConverter<ContributionConfig, String> {

    @Override
    public String convertToDatabaseColumn(ContributionConfig attribute) {
        return attribute == null ? null : ConfigJsonMapper.MAPPER.writeValueAsString(attribute);
    }

    @Override
    public ContributionConfig convertToEntityAttribute(String dbData) {
        return dbData == null ? null : ConfigJsonMapper.MAPPER.readValue(dbData, ContributionConfig.class);
    }
}
