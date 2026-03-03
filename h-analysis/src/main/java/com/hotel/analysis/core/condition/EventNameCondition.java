package com.hotel.analysis.core.condition;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class EventNameCondition extends CompareCondition {

    private int eventType;

    public EventNameCondition(CompareType compareType, Operator operator, float thresholdLow, float thresholdHigh, Integer eventType) {
        super(compareType, operator, thresholdLow, thresholdHigh);
        this.eventType = eventType;
    }

    @JsonCreator
    public static EventNameCondition fromJson(
            @JsonProperty("type") Integer eventType,
            @JsonProperty("time") String rangeExpr
    ) {
        CompareCondition base = CompareCondition.parseCompareExpression(CompareType.OFFSET, rangeExpr);
        if (base == null || eventType == null) return null;
        return new EventNameCondition(base.compareType, base.operator, base.thresholdLow, base.thresholdHigh, eventType);
    }

}
