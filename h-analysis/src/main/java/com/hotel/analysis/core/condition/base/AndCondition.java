package com.hotel.analysis.core.condition.base;

import java.util.Date;
import java.util.List;

/**
 * AND 组合条件（不短路），继承公共基类。
 * 行为：
 * - 当前分钟原生值 = 所有子条件当分钟都为 true 才为 true；
 * - 仍然会调用所有子条件的 match()，以推进它们的内部状态/时间同步。
 */
public class AndCondition extends CompositeConditionBase {

    public AndCondition(List<ICondition> conditions) {
        this(conditions, null);
    }

    public AndCondition(List<ICondition> conditions, Integer durationMinutes) {
        super(conditions, durationMinutes);
    }

    @Override
    protected boolean evaluateMinute(Date baseTime, Date time) {
        boolean andNow = true;
        for (ICondition c : conditions) {
            // 不短路
            if (!c.match(baseTime, time)) {
                andNow = false;
            }
        }
        return andNow;
    }
}