package com.sporty.group.jackpot.jackpot.usecase;

import com.sporty.group.common.model.UseCase;

import java.util.UUID;

/**
 * Use case: fetch a jackpot by id.
 */
public record GetJackpot(UUID id) implements UseCase {
}
