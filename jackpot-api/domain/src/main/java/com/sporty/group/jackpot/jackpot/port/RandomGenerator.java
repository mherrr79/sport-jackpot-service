package com.sporty.group.jackpot.jackpot.port;

/**
 * Outbound port for randomness. Isolated behind a port so the reward decision is deterministic and
 * testable.
 */
public interface RandomGenerator {

    /**
     * @return a uniformly distributed value in [0, 1)
     */
    double nextDouble();
}
