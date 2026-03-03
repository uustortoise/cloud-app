package com.hotel.analysis.core.condition.base;

import java.util.Arrays;

public class ReportConditions {

    public static ICondition and(ICondition... conditions) {
        return new AndCondition(Arrays.asList(conditions));
    }

    public static ICondition or(ICondition... conditions) {
        return new OrCondition(Arrays.asList(conditions));
    }

    public static ICondition not(ICondition condition) {
        return new NotCondition(condition);
    }
}
