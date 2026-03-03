package com.hotel.analysis.core.cache.window;

import java.util.OptionalDouble;

public class EmptyWindow implements IWindow {

    public static final EmptyWindow INSTANCE = new EmptyWindow(0);

    private long timestamp;

    public EmptyWindow(int windowSize) {
        this.timestamp = 0;
    }

    @Override
    public long getTimestamp() {
        return timestamp;
    }

    @Override
    public void add(long timestamp, float value) {
        this.timestamp = timestamp;
    }

    @Override
    public OptionalDouble getWindowValue(long timestamp) {
        return OptionalDouble.empty();
    }

    @Override
    public OptionalDouble getWindowValue(long timestamp, int offset) {
        return OptionalDouble.empty();
    }

    @Override
    public OptionalDouble getWindowValue(long timestamp, boolean includeNow) {
        return OptionalDouble.empty();
    }

    @Override
    public OptionalDouble getWindowValue(long timestamp, boolean includeNow, int offset) {
        return OptionalDouble.empty();
    }

    @Override
    public OptionalDouble getPendingValue(long timestamp) {
        return OptionalDouble.empty();
    }

    @Override
    public void syncTimestamp(long timestamp, boolean isAdd) {
        this.timestamp = timestamp;
    }

    @Override
    public void reset() {
    }

    @Override
    public int size() {
        return 0;
    }

    @Override
    public void setWindowSize(int windowSize) {
    }

    @Override
    public int getWindowSize() {
        return 0;
    }

}
