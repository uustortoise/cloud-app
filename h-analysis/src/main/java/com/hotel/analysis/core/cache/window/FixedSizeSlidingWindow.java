package com.hotel.analysis.core.cache.window;

import java.util.Iterator;
import java.util.OptionalDouble;

public class FixedSizeSlidingWindow extends AbstractSlidingWindow {

    public FixedSizeSlidingWindow(int windowSize) {
        super(windowSize);
    }

    private OptionalDouble getPreviousValue(int offset, boolean includeNow) {
        int size = window.size();
        int index = size - 1 - offset;

        if (includeNow && pendingValue != null) {
            if (offset == 0) {
                return OptionalDouble.of(pendingValue);
            } else {
                index += 1;
            }
        }

        if (index < 0 || index >= size) {
            return OptionalDouble.empty();
        }

        // 遍历优化
        if (index < size / 2) {
            int i = 0;
            for (Float f : window) {
                if (i == index) return OptionalDouble.of(f);
                i++;
            }
        } else {
            int i = size - 1;
            Iterator<Float> iter = window.descendingIterator();
            while (iter.hasNext()) {
                Float f = iter.next();
                if (i == index) return OptionalDouble.of(f);
                i--;
            }
        }
        return OptionalDouble.empty();
    }

    @Override
    public OptionalDouble getWindowValue(long timestamp) {
        syncTimestamp(timestamp, false);
        return getPreviousValue(0, true);
    }

    @Override
    public OptionalDouble getWindowValue(long timestamp, int offset) {
        syncTimestamp(timestamp, false);
        return getPreviousValue(offset, true);
    }

    @Override
    public OptionalDouble getWindowValue(long timestamp, boolean includeNow) {
        syncTimestamp(timestamp, false);
        return getPreviousValue(0, includeNow);
    }

    @Override
    public OptionalDouble getWindowValue(long timestamp, boolean includeNow, int offset) {
        syncTimestamp(timestamp, false);
        return getPreviousValue(offset, includeNow);
    }
}