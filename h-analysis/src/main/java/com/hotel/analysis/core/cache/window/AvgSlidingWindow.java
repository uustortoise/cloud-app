package com.hotel.analysis.core.cache.window;

import java.util.OptionalDouble;

public class AvgSlidingWindow extends AbstractSlidingWindow {

    public AvgSlidingWindow(int windowSize) {
        super(windowSize);
    }

    private OptionalDouble getAvg(boolean includeNow) {
        int count = window.size();
        double sum = window.stream().mapToDouble(Float::doubleValue).sum();
        if (includeNow && pendingValue != null) {
            sum += pendingValue;
            count++;
        }
        return count > 0 ? OptionalDouble.of(sum / count) : OptionalDouble.empty();
    }

    @Override
    public OptionalDouble getWindowValue(long timestamp) {
        syncTimestamp(timestamp, false);
        return getAvg(true);
    }

    @Override
    public OptionalDouble getWindowValue(long timestamp, int offset) {
        return getWindowValue(timestamp);
    }

    @Override
    public OptionalDouble getWindowValue(long timestamp, boolean includeNow) {
        syncTimestamp(timestamp, false);
        return getAvg(includeNow);
    }

    @Override
    public OptionalDouble getWindowValue(long timestamp, boolean includeNow, int offset) {
        return getWindowValue(timestamp, includeNow);
    }
}