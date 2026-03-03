package com.hotel.analysis.core.cache.window;

import java.util.OptionalDouble;

public interface IWindow {

    long getTimestamp();

    void add(long timestamp, float value);

    OptionalDouble getWindowValue(long timestamp);

    OptionalDouble getWindowValue(long timestamp, int offset);

    OptionalDouble getWindowValue(long timestamp, boolean includeNow);

    OptionalDouble getWindowValue(long timestamp, boolean includeNow, int offset);

    OptionalDouble getPendingValue(long timestamp);

    void syncTimestamp(long timestamp, boolean isAdd);

    void reset();

    int size();

    void setWindowSize(int windowSize);

    int getWindowSize();
}
