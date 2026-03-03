package com.hotel.analysis.core.cache.window;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.OptionalDouble;

public class MaxSlidingWindow extends AbstractSlidingWindow {

    private final Deque<Float> maxDeque = new ArrayDeque<>();

    public MaxSlidingWindow(int windowSize) {
        super(windowSize);
    }

    @Override
    protected void pushValue(float v) {
        window.addLast(v);
        while (!maxDeque.isEmpty() && maxDeque.peekLast() < v) {
            maxDeque.pollLast();
        }
        maxDeque.addLast(v);
        if (windowSize > 0 && window.size() > windowSize) {
            float evicted = window.pollFirst();
            if (!maxDeque.isEmpty() && maxDeque.peekFirst().equals(evicted)) {
                maxDeque.pollFirst();
            }
        }
    }

    private OptionalDouble getMax(boolean includeNow) {
        OptionalDouble base = maxDeque.isEmpty()
                ? OptionalDouble.empty()
                : OptionalDouble.of(maxDeque.peekFirst());
        if (includeNow && pendingValue != null) {
            return base.isPresent()
                    ? OptionalDouble.of(Math.max(base.getAsDouble(), pendingValue))
                    : OptionalDouble.of(pendingValue);
        }
        return base;
    }

    @Override
    public OptionalDouble getWindowValue(long timestamp) {
        syncTimestamp(timestamp, false);
        return getMax(true);
    }

    @Override
    public OptionalDouble getWindowValue(long timestamp, int offset) {
        return getWindowValue(timestamp);
    }

    @Override
    public OptionalDouble getWindowValue(long timestamp, boolean includeNow) {
        syncTimestamp(timestamp, false);
        return getMax(includeNow);
    }

    @Override
    public OptionalDouble getWindowValue(long timestamp, boolean includeNow, int offset) {
        return getWindowValue(timestamp, includeNow);
    }
}