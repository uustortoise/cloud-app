package com.hotel.analysis.core.condition.base;

import java.util.Date;

public class NotCondition implements ICondition {

    private final ICondition inner;

    public NotCondition(ICondition inner) {
        this.inner = inner;
    }

    @Override
    public boolean match(Date baseTime, Date time) {
        return !inner.match(baseTime, time);
    }

}
