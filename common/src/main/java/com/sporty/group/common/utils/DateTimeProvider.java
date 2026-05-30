package com.sporty.group.common.utils;

import static java.time.ZoneOffset.UTC;

import java.time.Clock;
import java.time.Instant;

/**
 * This class must be used in all places where date/time is needed. It provides an ability to test code using
 * date/time.
 */
public final class DateTimeProvider {

    private DateTimeProvider() {}

    private static Clock clock = Clock.systemUTC();

    public static void setClock(String instant) {
        DateTimeProvider.clock = Clock.fixed(Instant.parse(instant), UTC);
    }

    public static void resetClock() {
        DateTimeProvider.clock = Clock.systemUTC();
    }

    public static Instant now() {
        return Instant.now(clock);
    }
}
