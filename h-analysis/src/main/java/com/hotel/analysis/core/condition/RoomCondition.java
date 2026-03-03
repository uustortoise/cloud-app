package com.hotel.analysis.core.condition;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.hotel.analysis.core.cache.window.EmptyWindow;
import com.hotel.analysis.core.cache.window.IWindow;
import com.hotel.analysis.core.cache.window.IWindowProvider;
import com.hotel.analysis.core.cache.window.StatWindowFactory;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class RoomCondition extends CompareCondition implements IWindowProvider {

    private int sensorType;
    private float percent;
    private int offset;
    private float offsetPercent;
    private IWindow window;

    public RoomCondition(int sensorType, CompareType compareType, Operator operator,
                         float thresholdLow, float thresholdHigh, float percent, int offset, float offsetPercent) {
        super(compareType, operator, thresholdLow, thresholdHigh);
        this.sensorType = sensorType;
        this.percent = percent;
        this.offset = offset;
        this.offsetPercent = offsetPercent;
        this.window = EmptyWindow.INSTANCE;
    }

    @JsonCreator
    public static RoomCondition fromJson(
            @JsonProperty("type") int sensorType,
            @JsonProperty("op") String compareType,
            @JsonProperty("range") String rangeExpr,
            @JsonProperty("p") Float percent,
            @JsonProperty("offset") Integer offset,
            @JsonProperty("p2") Float offsetPercent
    ) {
        int safeOffset = offset != null ? offset : 0;
        float safePercent = percent != null ? percent : 0;
        float safeOffsetPercent = offsetPercent != null ? offsetPercent : 1f;
        return fromRangeExpression(sensorType, getCompareTypeFromString(compareType, CompareType.OFFSET), rangeExpr, safePercent, safeOffset, safeOffsetPercent);
    }

    public static RoomCondition fromRangeExpression(int sensorType, CompareType compareType, String rangeExpr,
                                                    float percent, int offset, float offsetPercent) {
        CompareCondition base = CompareCondition.parseCompareExpression(compareType, rangeExpr);
        if (base == null) return null;
        return new RoomCondition(sensorType, base.compareType, base.operator, base.thresholdLow, base.thresholdHigh
                , percent, offset, offsetPercent);
    }

    /**
     * 给定一个 value，计算其在 [thresholdLow, thresholdHigh) 区间内的百分比位置：
     * - 小于下限时返回 0
     * - 大于等于上限时返回 1
     * - 中间值返回归一化百分比
     * - 区间非法（无穷或差值为 0）时返回 NaN
     */
    public float getRangePercent(float value) {
        if (Float.isInfinite(thresholdLow) || Float.isInfinite(thresholdHigh)) {
            return Float.NaN; // 区间无界
        }
        float range = thresholdHigh - thresholdLow;
        if (range <= 0.00001f) return Float.NaN; // 区间非法（上下限相等）

        float rawPercent = (value - thresholdLow) / range;
        return Math.max(0f, Math.min(1f, rawPercent));
    }

    @Override
    public IWindow create(StatWindowFactory factory, Map<String, Object> options) {
        window = factory.createWindows(offset, compareType, options);
        return window;
    }

    @Override
    public void addWindowValue(long time, int sensorType, float value) {
        if (sensorType == this.sensorType) {
            window.add(time, value);
        }
    }

    @Override
    public int getWindowSize() {
        return offset;
    }

}