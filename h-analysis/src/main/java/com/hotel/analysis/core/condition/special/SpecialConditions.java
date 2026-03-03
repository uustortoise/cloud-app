package com.hotel.analysis.core.condition.special;

import java.util.Arrays;

public class SpecialConditions {

    public static ISpecialCondition and(ISpecialCondition... conditions) {
        return new AndSpecialCondition(Arrays.asList(conditions));
    }

    public static ISpecialCondition or(ISpecialCondition... conditions) {
        return new OrSpecialCondition(Arrays.asList(conditions));
    }

    public static ISpecialCondition not(ISpecialCondition condition) {
        return new NotSpecialCondition(condition);
    }
}
