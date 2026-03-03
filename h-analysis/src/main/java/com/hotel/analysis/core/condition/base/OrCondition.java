package com.hotel.analysis.core.condition.base;

import java.util.Date;
import java.util.List;

/**
 * OR 组合条件（不短路），继承公共基类。
 * 行为：
 * - 当前分钟原生值 = 至少一个子条件当分钟为 true；
 * - 仍然会调用所有子条件的 match()，以推进它们的内部状态/时间同步。
 */
public class OrCondition extends CompositeConditionBase {

    public OrCondition(List<ICondition> conditions) {
        this(conditions, null);
    }

    public OrCondition(List<ICondition> conditions, Integer durationMinutes) {
        super(conditions, durationMinutes);
    }

    @Override
    protected boolean evaluateMinute(Date baseTime, Date time) {
        boolean orNow = false;
        for (ICondition c : conditions) {
            // 不短路
            if (c.match(baseTime, time)) {
                orNow = true;
            }
        }
        return orNow;
    }
}