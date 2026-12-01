package com.launcher.common.time;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MonotonicDeadlineTest {

    @Test
    void should_reduce_remaining_budget_without_restarting_deadline() {
        //given
        AtomicLong nanoTime = new AtomicLong(50);
        MonotonicDeadline deadline = MonotonicDeadline.start(100, nanoTime::get);

        //when
        nanoTime.set(60);
        long first = deadline.remainingNanos();
        nanoTime.set(80);
        long second = deadline.remainingNanos();

        //then
        assertEquals(90L, first);
        assertEquals(70L, second);
    }

    @Test
    void should_return_zero_at_and_after_expiration() {
        //given
        AtomicLong nanoTime = new AtomicLong(50);
        MonotonicDeadline deadline = MonotonicDeadline.start(100, nanoTime::get);

        //when
        nanoTime.set(150);
        long atExpiration = deadline.remainingNanos();
        nanoTime.set(170);
        long afterExpiration = deadline.remainingNanos();

        //then
        assertEquals(0L, atExpiration);
        assertEquals(0L, afterExpiration);
    }

    @Test
    void should_preserve_remaining_budget_when_nano_time_wraps() {
        //given
        AtomicLong nanoTime = new AtomicLong(Long.MAX_VALUE - 2);
        MonotonicDeadline deadline = MonotonicDeadline.start(10, nanoTime::get);

        //when
        nanoTime.addAndGet(5);

        //then
        assertEquals(5L, deadline.remainingNanos());
    }

    @ParameterizedTest
    @ValueSource(longs = {0, -1, Long.MIN_VALUE})
    void should_reject_non_positive_budget(long budgetNanos) {
        assertThrows(
                IllegalArgumentException.class,
                () -> MonotonicDeadline.start(budgetNanos)
        );
    }

    @Test
    void should_reject_null_time_source() {
        assertThrows(
                NullPointerException.class,
                () -> MonotonicDeadline.start(100, null)
        );
    }
}
