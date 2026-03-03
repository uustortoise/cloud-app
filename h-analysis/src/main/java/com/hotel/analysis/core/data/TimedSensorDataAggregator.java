package com.hotel.analysis.core.data;

import com.hotel.analysis.core.cache.window.*;
import com.hotel.analysis.core.condition.CompareType;
import com.hotel.common.MutablePair;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.*;

@NoArgsConstructor
public class TimedSensorDataAggregator {

    //当前窗口值保留最大size的缓存
    private final Map<String, Map<Integer, FixedSizeSlidingWindow>> mCurrentWindows = new HashMap<>();
    //保留最后一次数据的值
    private final Map<String, Map<Integer, MutablePair<Long, Float>>> lastTimeValues = new HashMap<>();
    //avg跟max复用的缓存
    private final Map<String, Map<Integer, Map<CompareType, Map<Integer, IWindow>>>> windowsCache = new HashMap<>();
    //复用diff的缓存
    private final Map<String, Map<Integer, Map<CompareType, Map<Integer, Map<Integer, IWindow>>>>> diffWindowsCache = new HashMap<>();
    //所有其他窗口
    private final Map<String, Map<Integer, ArrayList<IWindow>>> mWindows = new HashMap<>();
    //所有相关类型
    @Getter
    private final Set<Integer> types = new HashSet<>();

    public void registerWindows(StatWindowFactory factory, String deviceId, int type, CompareType compareType, IWindowProvider iWindowProvider, HashMap<String, Object> options) {
        types.add(type);
        if (compareType == CompareType.OFFSET || compareType == CompareType.CURRENT) {
            updateFixWindows(deviceId, type, iWindowProvider);
        } else {
            Map<Integer, IWindow> w;
            if (compareType == CompareType.DIFF_MAX) {
                int lagMinutes = (int) options.getOrDefault(DiffMaxSlidingWindow.LAG_MINUTES, 1);
                w = diffWindowsCache.computeIfAbsent(deviceId, k -> new HashMap<>())
                        .computeIfAbsent(type, k -> new HashMap<>())
                        .computeIfAbsent(compareType, c -> new HashMap<>())
                        .computeIfAbsent(lagMinutes, l -> new HashMap<>());
                //更新最大窗口值
                FixedSizeSlidingWindow fixedSizeSlidingWindow
                        = updateFixWindows(deviceId, type, iWindowProvider
                        , Math.max(lagMinutes + 1, iWindowProvider.getWindowSize()));
                options.put(DiffMaxSlidingWindow.LAG_MINUTES, lagMinutes);
                options.put(DiffMaxSlidingWindow.BASE_WINDOW, fixedSizeSlidingWindow);
            } else {
                w = windowsCache.computeIfAbsent(deviceId, k -> new HashMap<>())
                        .computeIfAbsent(type, k -> new HashMap<>())
                        .computeIfAbsent(compareType, c -> new HashMap<>());
            }
            IWindow current = w.get(iWindowProvider.getWindowSize());
            if (current == null) {
                current = iWindowProvider.create(factory, options);
                w.put(iWindowProvider.getWindowSize(), current);
                mWindows.computeIfAbsent(deviceId, k -> new HashMap<>())
                        .computeIfAbsent(type, k -> new ArrayList<>())
                        .add(current);
            }
            iWindowProvider.setWindow(current);
        }
    }

    private FixedSizeSlidingWindow updateFixWindows(String deviceId, int type, IWindowProvider iWindowProvider) {
        return updateFixWindows(deviceId, type, iWindowProvider, null);
    }

    private FixedSizeSlidingWindow updateFixWindows(String deviceId, int type, IWindowProvider iWindowProvider, Integer windowSize) {
        windowSize = windowSize == null ? iWindowProvider.getWindowSize() : windowSize;
        Map<Integer, FixedSizeSlidingWindow> w = mCurrentWindows.computeIfAbsent(deviceId, k -> new HashMap<>());
        FixedSizeSlidingWindow current = w.get(type);
        if (current == null) {
            current = new FixedSizeSlidingWindow(windowSize);
            w.put(type, current);
        } else {
            if (current.getWindowSize() < windowSize) {
                current.setWindowSize(windowSize);
            }
        }
        iWindowProvider.setWindow(current);
        return current;
    }

    public void add(long time, String deviceId, int type, float value, float lastTimeValue) {
        MutablePair<Long, Float> last = lastTimeValues.computeIfAbsent(deviceId, k -> new HashMap<>()).computeIfAbsent(type
                , k -> new MutablePair<>(0L, 0f));
        last.first = time;
        last.second = lastTimeValue;
        Map<Integer, FixedSizeSlidingWindow> cWindowMap = mCurrentWindows.get(deviceId);
        if (cWindowMap != null) {
            FixedSizeSlidingWindow cWindow = cWindowMap.get(type);
            if (cWindow != null) {
                cWindow.add(time, value);
            }
        }
        Map<Integer, ArrayList<IWindow>> windows = mWindows.get(deviceId);
        if (windows != null) {
            ArrayList<IWindow> typeWindows = windows.get(type);
            if (typeWindows != null) {
                for (IWindow window : typeWindows) {
                    window.add(time, value);
                }
            }
        }
    }

    // 获取某个设备某个类型的最后一次值
    public OptionalDouble getCurrentLastTimeValue(long time, String deviceId, int type) {
        Map<Integer, MutablePair<Long, Float>> typeMap = lastTimeValues.get(deviceId);
        if (typeMap == null) return OptionalDouble.empty();
        MutablePair<Long, Float> pair = typeMap.get(type);
        if (pair == null) return OptionalDouble.empty();

        // 如果时间不同步，返回空
        if (!pair.first.equals(time)) {
            return OptionalDouble.empty();
            // 或者：return OptionalDouble.of(0.0);
        }

        return OptionalDouble.of(pair.second);
    }

    // 获取某个设备所有类型最后一次值的合计
    public OptionalDouble getCurrentLastTotal(long time, String deviceId) {
        Map<Integer, MutablePair<Long, Float>> typeMap = lastTimeValues.get(deviceId);
        if (typeMap == null) return OptionalDouble.empty();

        double sum = typeMap.values().stream()
                .filter(pair -> pair.first.equals(time)) // 只算时间同步的
                .mapToDouble(p -> p.second)
                .sum();

        // 如果一个都没有匹配，返回 empty
        if (sum == 0 && typeMap.values().stream().noneMatch(p -> p.first.equals(time))) {
            return OptionalDouble.empty();
        }

        return OptionalDouble.of(sum);
    }

}