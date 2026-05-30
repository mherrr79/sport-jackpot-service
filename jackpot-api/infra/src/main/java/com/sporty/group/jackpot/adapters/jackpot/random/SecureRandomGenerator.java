package com.sporty.group.jackpot.adapters.jackpot.random;

import com.sporty.group.jackpot.jackpot.port.RandomGenerator;
import org.springframework.stereotype.Component;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Default {@link RandomGenerator} backed by {@link ThreadLocalRandom}.
 */
@Component
public class SecureRandomGenerator implements RandomGenerator {

    @Override
    public double nextDouble() {
        return ThreadLocalRandom.current().nextDouble();
    }
}
