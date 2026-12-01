package com.launcher.common.time;

import java.util.Objects;
import java.util.function.LongSupplier;

public final class MonotonicDeadline {

    private final long budgetNanos;
    private final LongSupplier nanoTime;
    private final long startedAtNanos;

    private MonotonicDeadline(long budgetNanos, LongSupplier nanoTime) {
        if (budgetNanos <= 0) {
            throw new IllegalArgumentException("budgetNanos must be positive");
        }

        this.budgetNanos = budgetNanos;
        this.nanoTime = Objects.requireNonNull(nanoTime, "nanoTime");
        this.startedAtNanos = this.nanoTime.getAsLong();
    }

    public static MonotonicDeadline start(long budgetNanos) {
        return start(budgetNanos, System::nanoTime);
    }

    public static MonotonicDeadline start(long budgetNanos, LongSupplier nanoTime) {
        return new MonotonicDeadline(budgetNanos, nanoTime);
    }

    public long remainingNanos() {
        long elapsedNanos = nanoTime.getAsLong() - startedAtNanos;

        if (elapsedNanos < 0 || elapsedNanos >= budgetNanos) {
            return 0;
        }

        return budgetNanos - elapsedNanos;
    }
}
