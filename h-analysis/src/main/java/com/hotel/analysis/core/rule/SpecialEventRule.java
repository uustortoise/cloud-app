package com.hotel.analysis.core.rule;

import com.hotel.analysis.core.cache.EventDataWindows;
import com.hotel.analysis.core.condition.special.BasicSpecialCondition;
import com.hotel.model.EventMeta;
import com.hotel.model.user.GroupEventStatus;
import lombok.Data;

import java.util.*;

@Data
public class SpecialEventRule implements ISpecialEventRule {

    private ArrayList<BasicSpecialCondition> startConditions = new ArrayList<>();
    private ArrayList<BasicSpecialCondition> durationConditions = new ArrayList<>();
    private ArrayList<BasicSpecialCondition> endConditions = new ArrayList<>();
    private Integer eventType;
    private Set<Integer> requiresNotState;
    private int priority = 0;
    private boolean isNotify = false;
    private boolean notMatchEndReset = true;

    public SpecialEventRule(Integer eventType) {
        this.eventType = eventType;
        requiresNotState = new HashSet<>();
    }

    public void addStartCondition(BasicSpecialCondition condition) {
        if (condition == null)
            return;
        //先添加从1开始编号
        startConditions.add(condition);
        condition.setName(String.format("Start_%d_%d", eventType, startConditions.size()));
    }

    public void addDurationCondition(BasicSpecialCondition condition) {
        if (condition == null)
            return;
        //先添加从1开始编号
        durationConditions.add(condition);
        condition.setName(String.format("Duration_%d_%d", eventType, durationConditions.size()));
    }

    public void addEndCondition(BasicSpecialCondition condition) {
        if (condition == null)
            return;
        //先添加从1开始编号
        endConditions.add(condition);
        condition.setName(String.format("End_%d_%d", eventType, endConditions.size()));
    }

    public SpecialEventMatchResult matches(List<BasicSpecialCondition> conditions, GroupEventStatus status, EventDataWindows recentData, Calendar current) {
        if (conditions == null || conditions.isEmpty()) {
            return SpecialEventMatchResult.NotMatched;
        }
        EventMeta meta = status.getEventMetaData();
        for (BasicSpecialCondition condition : conditions) {
            if (condition.matches(status, recentData, current)) {
                int duration = meta.addDuration(condition.getName()); //累加持续时间
                if (duration >= condition.getMinActiveDuration()) {
                    SpecialEventMatchResult result = new SpecialEventMatchResult();
                    result.setMatched(true);
                    result.setMatchedName(condition.getName());
                    Calendar start = Calendar.getInstance();
                    start.setTime(current.getTime());
                    start.add(Calendar.MINUTE, -duration + 1);
                    result.setTime(start.getTime());
                    meta.putDuration(condition.getName(), 0);      //清空持续时间
                    return result;
                }
            } else {
                meta.putDuration(condition.getName(), 0);  //清空持续时间
            }
        }
        return SpecialEventMatchResult.NotMatched;
    }

    @Override
    public Integer getEventType() {
        return eventType;
    }

    @Override
    public Set<Integer> getRequiresNotEventType() {
        return requiresNotState;
    }

    @Override
    public int getPriority() {
        return priority;
    }

    @Override
    public boolean isNotify() {
        return isNotify;
    }

    @Override
    public boolean notMatchEndReset() {
        return notMatchEndReset;
    }

    @Override
    public SpecialEventMatchResult startMatches(GroupEventStatus status, EventDataWindows recentData, Calendar current) {
        return matches(startConditions, status, recentData, current);
    }

    @Override
    public SpecialEventMatchResult durationMatches(GroupEventStatus status, EventDataWindows recentData, Calendar current) {
        return matches(durationConditions, status, recentData, current);
    }

    @Override
    public SpecialEventMatchResult endMatches(GroupEventStatus status, EventDataWindows recentData, Calendar current) {
        return matches(endConditions, status, recentData, current);
    }

}
