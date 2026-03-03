package com.hotel.analysis.core.rule;

import com.hotel.analysis.core.condition.RoomCondition;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class RoomRule {

    private final int roomType;
    private final String deviceId;
    private final float activeThreshold;
    private final List<RoomCondition> conditions;

    public RoomRule(int roomType, String deviceId, float activeThreshold) {
        this.roomType = roomType;
        this.deviceId = deviceId;
        this.activeThreshold = activeThreshold;
        this.conditions = new ArrayList<>();
    }

    public void addCondition(RoomCondition ruleCondition) {
        conditions.add(ruleCondition);
    }

    public float generateActiveScore(long time) {
        float activeScore = 0f;
        for (RoomCondition condition : conditions) {
            float currentValue = (float) condition.getWindow().getPendingValue(time).orElse(0f);
            if (currentValue > 0) {
                float curRangePercent = condition.getRangePercent(currentValue);
                if (condition.getOffset() > 0) {  //需要比较过去的数据
                    float preRangePercent = condition.getRangePercent((float)
                            condition.getWindow().getWindowValue(time, condition.getOffset()).orElse(0f));
                    float offsetPercent = curRangePercent - preRangePercent;
                    if (offsetPercent > 0) {
                        activeScore = activeScore
                                + offsetPercent * condition.getOffsetPercent() * condition.getPercent();
                    }
                } else {
                    activeScore = activeScore + curRangePercent * condition.getPercent();
                }
            }
        }
        return activeScore >= activeThreshold ? activeScore : 0f;
    }

}