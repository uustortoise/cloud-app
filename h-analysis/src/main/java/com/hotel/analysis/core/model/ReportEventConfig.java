package com.hotel.analysis.core.model;

import com.hotel.analysis.core.condition.ReportEventCondition;
import com.hotel.analysis.core.condition.TimeRangeCondition;
import com.hotel.analysis.core.condition.base.AndCondition;
import com.hotel.analysis.core.condition.base.ICondition;
import com.hotel.analysis.core.condition.base.OrCondition;
import com.hotel.analysis.core.rule.ReportEventRule;
import com.hotel.model.user.GroupConfig;
import lombok.Data;
import lombok.ToString;
import org.apache.http.util.TextUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@Data
@ToString
public class ReportEventConfig {

    HashMap<Integer, ReportEventRule> reportEventRules;

    public ReportEventConfig(ArrayList<ReportEventRule> reportEventRules) {
        this.reportEventRules = new HashMap<>();
        for (ReportEventRule reportEventRule : reportEventRules) {
            this.reportEventRules.put(reportEventRule.getEventType(), reportEventRule);
        }
    }

    public static ReportEventConfig toReportEventConfig(ArrayList<GroupConfig.DayReportEvent> dayReportEvents) {
        ArrayList<ReportEventRule> reportEventRules = new ArrayList<>();
        if (dayReportEvents != null && !dayReportEvents.isEmpty()) {
            for (GroupConfig.DayReportEvent dayReportEvent : dayReportEvents) {
                ReportEventRule reportEventRule = new ReportEventRule(dayReportEvent.getEventType());
                if (dayReportEvent.getIgnoreStart() != null) {
                    reportEventRule.setIgnoreStart(dayReportEvent.getIgnoreStart());
                }
                if (dayReportEvent.getMinDurationMinutes() != null) {
                    reportEventRule.setMinDurationMinutes(dayReportEvent.getMinDurationMinutes());
                }
                reportEventRule.setStartTimeCondition(fromDayReportTimeExpr(dayReportEvent.getStartTimeExpr()));
                reportEventRule.setStartCondition(fromDayReportConditionConfig(dayReportEvent.getStartCondition()));
                reportEventRule.setEndTimeCondition(fromDayReportTimeExpr(dayReportEvent.getEndTimeExpr()));
                reportEventRule.setEndCondition(fromDayReportConditionConfig(dayReportEvent.getEndCondition()));
                reportEventRules.add(reportEventRule);
            }
        }
        return new ReportEventConfig(reportEventRules);
    }

    private static ArrayList<TimeRangeCondition> fromDayReportTimeExpr(String timeExpr) {
        if (TextUtils.isEmpty(timeExpr)) {
            return null;
        }
        ArrayList<TimeRangeCondition> timeRangeConditions = new ArrayList<>();
        for (String expr : timeExpr.split(";")) {
            TimeRangeCondition condition = TimeRangeCondition.parseCompareExpression(expr, true);
            if (condition != null) {
                timeRangeConditions.add(condition);
            }
        }
        return timeRangeConditions.isEmpty() ? null : timeRangeConditions;
    }

    private static ICondition fromDayReportConditionConfig(GroupConfig.DayReportConditionConfig config) {
        if (config == null) {
            return null;
        }
        if (config instanceof GroupConfig.CompositeConditionConfig) {
            GroupConfig.CompositeConditionConfig composite = (GroupConfig.CompositeConditionConfig) config;
            List<ICondition> conditions = new ArrayList<>();
            for (GroupConfig.DayReportConditionConfig child : composite.getConditions()) {
                ICondition childCondition = fromDayReportConditionConfig(child);
                if (childCondition != null) {
                    conditions.add(childCondition);
                }
            }
            switch (composite.getLogicOp().toLowerCase()) {
                case "and":
                    return new AndCondition(conditions, composite.getMinDurationMinutes());
                case "or":
                    return new OrCondition(conditions, composite.getMinDurationMinutes());
            }
        } else if (config instanceof GroupConfig.DayReportEventCondition) {
            GroupConfig.DayReportEventCondition atom = (GroupConfig.DayReportEventCondition) config;
            return ReportEventCondition.fromJson(atom.getSensorType()
                    , atom.getLocationType(), atom.getCompareType(), atom.getRangeExpr(), atom.getOffset(), atom.getDiffOffset(), atom.getDurationMinutes()
                    , atom.getCount(), atom.getRemind(), null);
        }
        return null;
    }

}
