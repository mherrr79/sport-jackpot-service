package com.sporty.group.jackpot.jackpot.usecase;

import com.sporty.group.common.model.UseCase;

import java.util.UUID;

/**
 * Query for a page of contributions made to a given jackpot.
 */
public record ListJackpotContributions(UUID jackpotId, int page, int size) implements UseCase {
}
