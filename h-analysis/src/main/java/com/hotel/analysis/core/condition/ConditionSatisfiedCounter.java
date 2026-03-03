package com.hotel.analysis.core.condition;

import lombok.Getter;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * 统计过去 N 次的条件满足情况
 */
public class ConditionSatisfiedCounter {
    private final int windowSize;
    private final Deque<Boolean> results;
    @Getter
    private int count;

    public ConditionSatisfiedCounter(int windowSize) {
        this.windowSize = windowSize;
        this.results = new ArrayDeque<>(windowSize);
    }

    public void add(boolean satisfied) {
        results.addLast(satisfied);
        if (satisfied) count++;
        if (results.size() > windowSize) {
            boolean removed = Boolean.TRUE.equals(results.pollFirst());
            if (removed) count--;
        }
    }

    public boolean isSatisfied(int required) {
        return count >= required;
    }

    public void reset() {
        results.clear();
        count = 0;
    }
}