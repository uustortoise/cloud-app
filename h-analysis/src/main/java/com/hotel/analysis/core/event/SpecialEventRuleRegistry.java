package com.hotel.analysis.core.event;

import com.hotel.analysis.core.condition.TimeRangeCondition;
import com.hotel.analysis.core.condition.special.BasicSpecialCondition;
import com.hotel.analysis.core.condition.special.LocationSpecialCondition;
import com.hotel.analysis.core.notify.rule.NotifyMinutesRule;
import com.hotel.analysis.core.notify.rule.minutes.NotifyMinuteRule35;
import com.hotel.analysis.core.notify.rule.minutes.NotifyMinuteRule36;
import com.hotel.analysis.core.notify.rule.minutes.NotifyMinuteRule37;
import com.hotel.analysis.core.rule.ISpecialEventRule;
import com.hotel.analysis.core.rule.SpecialEventRule;
import com.hotel.model.user.GroupConfig;
import lombok.Data;
import org.apache.http.util.TextUtils;

import java.util.ArrayList;
import java.util.List;

@Data
public class SpecialEventRuleRegistry {

    private List<ISpecialEventRule> rules;
    private List<NotifyMinutesRule> notifyRules;

    public SpecialEventRuleRegistry(List<ISpecialEventRule> rules, List<NotifyMinutesRule> notifyRules) {
        this.rules = rules != null ? rules : new ArrayList<>();
        this.notifyRules = notifyRules != null ? notifyRules : new ArrayList<>();
    }

    public static SpecialEventRuleRegistry toSpecialEventRuleRegistry(int groupId, ArrayList<GroupConfig.SpecialEvent> specialEvents) {
        List<ISpecialEventRule> specialEventRules = new ArrayList<>();
        if (specialEvents != null && !specialEvents.isEmpty()) {
            for (GroupConfig.SpecialEvent specialEvent : specialEvents) {
                SpecialEventRule reportEventRule = new SpecialEventRule(specialEvent.getEventType());
                if (specialEvent.getNotMatchEndReset() != null) {
                    reportEventRule.setNotMatchEndReset(specialEvent.getNotMatchEndReset());
                }
                if (specialEvent.getStartCondition() != null && specialEvent.getEndCondition() != null) {
                    for (GroupConfig.SpecialEventConditionConfig eventConditionConfig : specialEvent.getStartCondition()) {
                        reportEventRule.addStartCondition(toBasicSpecialCondition(eventConditionConfig));
                    }
                    for (GroupConfig.SpecialEventConditionConfig eventConditionConfig : specialEvent.getDurationCondition()) {
                        reportEventRule.addDurationCondition(toBasicSpecialCondition(eventConditionConfig));
                    }
                    for (GroupConfig.SpecialEventConditionConfig eventConditionConfig : specialEvent.getEndCondition()) {
                        reportEventRule.addEndCondition(toBasicSpecialCondition(eventConditionConfig));
                    }
                    specialEventRules.add(reportEventRule);
                }
            }
        }
        List<NotifyMinutesRule> notifyRules = new ArrayList<>();
        if (groupId == 19) {
            notifyRules.add(NotifyMinuteRule35.getTestInstance());
            notifyRules.add(NotifyMinuteRule36.getTestInstance());
            notifyRules.add(NotifyMinuteRule37.getTestInstance());
        } else {
            notifyRules.add(NotifyMinuteRule35.getInstance());
            notifyRules.add(NotifyMinuteRule36.getInstance());
            notifyRules.add(NotifyMinuteRule37.getInstance());
        }
        return new SpecialEventRuleRegistry(specialEventRules, notifyRules);
    }

    private static BasicSpecialCondition toBasicSpecialCondition(GroupConfig.SpecialEventConditionConfig eventConditionConfig) {
        BasicSpecialCondition basicSpecialCondition = new BasicSpecialCondition();
        basicSpecialCondition.setMinActiveDuration(eventConditionConfig.getMinActiveDuration());
        if (!TextUtils.isEmpty(eventConditionConfig.getTimeExpr())) {
            basicSpecialCondition.setTimeCondition(TimeRangeCondition.parseCompareExpression(eventConditionConfig.getTimeExpr(), true));
        }
        if (eventConditionConfig.getEventTypes() != null) {
            basicSpecialCondition.setEventTypes(eventConditionConfig.getEventTypes());
        }
        if (eventConditionConfig.getPreLocation() != null && eventConditionConfig.getPreLocation().getLocation() != null) {
            basicSpecialCondition.setPreLocationType(new LocationSpecialCondition(eventConditionConfig.getPreLocation().getLocation(), eventConditionConfig.getPreLocation().isNot()));
        }
        if (eventConditionConfig.getDurationLocation() != null && eventConditionConfig.getDurationLocation().getLocation() != null) {
            basicSpecialCondition.setDurationLocationType(new LocationSpecialCondition(eventConditionConfig.getDurationLocation().getLocation(), eventConditionConfig.getDurationLocation().isNot()));
        }
        return basicSpecialCondition;
    }

}
