package com.hotel.analysis.core.rule;

import com.hotel.analysis.core.condition.TimeRangeCondition;
import com.hotel.analysis.core.condition.base.ICondition;
import lombok.Data;

import java.util.ArrayList;
import java.util.Date;

@Data
public class ReportEventRule {

    int eventType;
    ICondition startCondition;
    ArrayList<TimeRangeCondition> startTimeCondition;
    ICondition endCondition;
    ArrayList<TimeRangeCondition> endTimeCondition;
    boolean ignoreStart = true;  //不管开始结束，都要计算全部条件
    int minDurationMinutes = 0;  //最小持续分钟

    public ReportEventRule(int eventType) {
        this.eventType = eventType;
    }

    public boolean matchStart(Date baseTime, Date time) {
        return match(startCondition, startTimeCondition, baseTime, time);
    }

    public boolean matchEnd(Date baseTime, Date time) {
        if (endCondition == null && endTimeCondition == null) {  //没有结束条件的时候，不满足开始条件算结束
            return !matchStart(baseTime, time);
        }
        return match(endCondition, endTimeCondition, baseTime, time);
    }

    private boolean match(ICondition conditions
            , ArrayList<TimeRangeCondition> timeRangeCondition, Date baseTime, Date time) {
        boolean matchTime = false;
        if (timeRangeCondition == null) {
            matchTime = true;
        } else {
            for (TimeRangeCondition tRangeCondition : timeRangeCondition) {
                if (tRangeCondition.matchTime(baseTime, time)) {
                    matchTime = true;
                    break;
                }
            }
        }
        if (!matchTime)
            return false;
        return conditions == null || conditions.match(baseTime, time);
    }

}