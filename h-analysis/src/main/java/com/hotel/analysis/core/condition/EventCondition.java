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
public class EventCondition extends CompareCondition implements IWindowProvider {

    private int sensorType;
    private float percent;
    private int offset;
    private IWindow window;

    public EventCondition(CompareType compareType, Operator operator, float thresholdLow, float thresholdHigh, int sensorType, int offset, float percent) {
        super(compareType, operator, thresholdLow, thresholdHigh);
        this.sensorType = sensorType;
        this.offset = offset;
        this.percent = percent;
        this.window = EmptyWindow.INSTANCE;
    }

    @JsonCreator
    public static EventCondition fromJson(
            @JsonProperty("type") Integer sensorType,
            @JsonProperty("op") String compareType,
            @JsonProperty("range") String rangeExpr,
            @JsonProperty("p") Float percent,
            @JsonProperty("offset") Integer offset
    ) {
        CompareCondition base = CompareCondition.parseCompareExpression(getCompareTypeFromString(compareType, CompareType.OFFSET), rangeExpr);
        if (base == null || sensorType == null) return null;
        float safePercent = percent != null ? percent : 0;
        int safeOffset = offset != null ? offset : 0;
        return new EventCondition(base.compareType, base.operator, base.thresholdLow, base.thresholdHigh, sensorType, safeOffset, safePercent);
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
