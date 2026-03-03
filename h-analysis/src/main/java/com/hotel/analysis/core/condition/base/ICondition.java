package com.hotel.analysis.core.condition.base;

import java.util.Date;

public interface ICondition {
    boolean match(Date baseTime, Date time);
}
