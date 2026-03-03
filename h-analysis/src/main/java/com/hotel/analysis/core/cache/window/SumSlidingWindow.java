package com.hotel.analysis.core.cache.window;

import java.util.OptionalDouble;

public class SumSlidingWindow extends AbstractSlidingWindow {

    public SumSlidingWindow(int windowSize) {
        super(windowSize);
    }

    private OptionalDouble getSum(boolean includeNow) {
        double sum = window.stream().mapToDouble(Float::doubleValue).sum();
        if (includeNow && pendingValue != null) {
            sum += pendingValue;
        }
        return OptionalDouble.of(sum);
    }

    @Override
    public OptionalDouble getWindowValue(long timestamp) {
        syncTimestamp(timestamp, false);
        return getSum(true);
    }

    @Override
    public OptionalDouble getWindowValue(long timestamp, int offset) {
        return getWindowValue(timestamp);
    }

    @Override
    public OptionalDouble getWindowValue(long timestamp, boolean includeNow) {
        syncTimestamp(timestamp, false);
        return getSum(includeNow);
    }

    @Override
    public OptionalDouble getWindowValue(long timestamp, boolean includeNow, int offset) {
        return getWindowValue(timestamp, includeNow);
    }
}