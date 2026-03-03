package com.hotel.analysis.core.cache.window;

import java.util.OptionalDouble;

public class DiffMaxSlidingWindow extends MaxSlidingWindow {

    public static final String LAG_MINUTES = "lagMinutes";
    public static final String BASE_WINDOW = "baseWindow";

    private final FixedSizeSlidingWindow baseWindow;
    private final int lagMinutes;

    public DiffMaxSlidingWindow(FixedSizeSlidingWindow baseWindow, int windowSize, int lagMinutes) {
        super(windowSize);
        if (baseWindow == null) throw new IllegalArgumentException("baseWindow must not be null");
        this.baseWindow = baseWindow;
        this.lagMinutes = Math.max(1, lagMinutes);
    }

    @Override
    public void add(long timestamp, float value) {
        // 从共享序列窗口获取 lag 分钟前的值（与 pandas: shift(lag).fillna(0) 一致）
        OptionalDouble pastOpt = baseWindow.getWindowValue(timestamp, lagMinutes);
        float past = (float) pastOpt.orElse(0.0f);
        float diff = value - past;
        super.add(timestamp, diff);
    }

}
