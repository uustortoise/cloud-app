package com.hotel.analysis.core.cache.window;

import com.hotel.analysis.core.condition.CompareType;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.BiFunction;

@Component
public class StatWindowFactory {

    private final Map<CompareType, BiFunction<Integer, Map<String, Object>, IWindow>> registry =
            new EnumMap<>(CompareType.class);

    public StatWindowFactory() {
        register(CompareType.OFFSET, (size, opts) -> new FixedSizeSlidingWindow(size));
        register(CompareType.MAX, (size, opts) -> new MaxSlidingWindow(size));
        register(CompareType.AVG, (size, opts) -> new AvgSlidingWindow(size));
        register(CompareType.AVG_PERCENT, (size, opts) -> new AvgSlidingWindow(size));
        register(CompareType.SUM, (size, opts) -> new SumSlidingWindow(size));
        register(CompareType.DIFF_MAX, (size, opts) -> {
            Object bw = opts.get(DiffMaxSlidingWindow.BASE_WINDOW);
            if (!(bw instanceof FixedSizeSlidingWindow)) {
                return EmptyWindow.INSTANCE;
            }
            int lag = (int) opts.getOrDefault(DiffMaxSlidingWindow.LAG_MINUTES, 1);
            return new DiffMaxSlidingWindow((FixedSizeSlidingWindow) bw, Math.max(1, size), lag);
        });
    }

    public void register(CompareType type, BiFunction<Integer, Map<String, Object>, IWindow> constructor) {
        if (type != null && constructor != null) {
            registry.put(type, constructor);
        }
    }

    public IWindow createWindows(int windowSize, CompareType type, Map<String, Object> options) {
        BiFunction<Integer, Map<String, Object>, IWindow> fn = registry.get(type);
        if (fn == null) return EmptyWindow.INSTANCE;
        return fn.apply(windowSize, options != null ? options : Collections.emptyMap());
    }

}
