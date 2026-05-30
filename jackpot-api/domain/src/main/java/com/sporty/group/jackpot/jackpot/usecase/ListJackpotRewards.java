package com.sporty.group.jackpot.jackpot.usecase;

import com.sporty.group.common.model.UseCase;

import java.util.UUID;

/**
 * Query for a page of rewards awarded for a given jackpot.
 */
public record ListJackpotRewards(UUID jackpotId, int page, int size) implements UseCase {
}
