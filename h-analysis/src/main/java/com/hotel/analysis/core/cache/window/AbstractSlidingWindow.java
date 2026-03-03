package com.hotel.analysis.core.cache.window;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.OptionalDouble;

public abstract class AbstractSlidingWindow implements IWindow {

    protected int windowSize;
    protected long mTimestamp;
    protected Float pendingValue = null;

    protected final Deque<Float> window = new ArrayDeque<>();

    public AbstractSlidingWindow(int windowSize) {
        this.windowSize = windowSize;
    }

    @Override
    public long getTimestamp() {
        return mTimestamp;
    }

    @Override
    public void add(long timestamp, float value) {
        syncTimestamp(timestamp, true);
        pendingValue = value;
    }

    @Override
    public OptionalDouble getPendingValue(long timestamp) {
        syncTimestamp(timestamp, false);
        return pendingValue != null ? OptionalDouble.of(pendingValue) : OptionalDouble.empty();
    }

    @Override
    public void syncTimestamp(long timestamp, boolean isAdd) {
        if (mTimestamp == 0) {
            this.mTimestamp = timestamp;
            return;
        }
        long diffMinutes = (timestamp - mTimestamp) / 60000;
        if (diffMinutes <= 0) {
            return;
        }

        // 先处理上一分钟
        if (pendingValue != null) {
            flushPending();       // 上一分钟有真实值
        } else {
            pushValue(0f);        // 上一分钟无数据 → 补一个 0
        }

        // 再处理中间分钟 (m0+1 … m1-1)
        if (diffMinutes > 1) {
            long midZeros = Math.min(diffMinutes - 1, windowSize - 1);
            fillZeros(midZeros);
        }

        // 进入新分钟，初始化为 0（等待 add 覆盖）
        pendingValue = 0f;
        this.mTimestamp = timestamp;
    }

    protected void flushPending() {
        if (pendingValue != null) {
            pushValue(pendingValue);
            pendingValue = null;
        }
    }

    protected void fillZeros(long count) {
        for (int i = 0; i < count; i++) {
            pushValue(0f);
        }
    }

    protected void pushValue(float v) {
        window.addLast(v);
        if (windowSize > 0 && window.size() > windowSize) {
            window.pollFirst();
        }
    }

    @Override
    public void reset() {
        window.clear();
        pendingValue = null;
        mTimestamp = 0;
    }

    @Override
    public int size() {
        return window.size();
    }

    @Override
    public void setWindowSize(int windowSize) {
        this.windowSize = windowSize;
        reset();
    }

    @Override
    public int getWindowSize() {
        return windowSize;
    }

    // 子类必须实现具体聚合逻辑
    public abstract OptionalDouble getWindowValue(long timestamp);

    public abstract OptionalDouble getWindowValue(long timestamp, int offset);

    public abstract OptionalDouble getWindowValue(long timestamp, boolean includeNow);

    public abstract OptionalDouble getWindowValue(long timestamp, boolean includeNow, int offset);
}