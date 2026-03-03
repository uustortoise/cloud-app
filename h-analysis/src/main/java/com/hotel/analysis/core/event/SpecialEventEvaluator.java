package com.hotel.analysis.core.event;

import com.hotel.analysis.core.cache.EventDataWindows;
import com.hotel.analysis.core.condition.NotifyEventCondition;
import com.hotel.analysis.core.notify.rule.NotifyMinutesRule;
import com.hotel.analysis.core.rule.ISpecialEventRule;
import com.hotel.analysis.core.rule.SpecialEventMatchResult;
import com.hotel.common.utils.StringUtils;
import com.hotel.model.EventMeta;
import com.hotel.model.user.GroupEventStatus;
import com.hotel.model.user.NotificationLog;
import com.hotel.model.user.UserInfo;
import com.hotel.model.user.analysis.SpecialEventType;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

public class SpecialEventEvaluator {

    /**
     * 事件规则注册与查询
     */
    private final SpecialEventRuleRegistry ruleRegistry;

    public SpecialEventEvaluator(SpecialEventRuleRegistry ruleRegistry) {
        this.ruleRegistry = ruleRegistry;
    }

    public List<GroupEventStatus> evaluateCandidates(SpecialEventContext context, Date time, EventDataWindows recentData) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(time);
        List<GroupEventStatus> candidates = new ArrayList<>();

        for (ISpecialEventRule rule : ruleRegistry.getRules()) {
            //获取事件状态
            GroupEventStatus status = context.getEventStatus(rule.getEventType());
            if (status.getStatus() == 1) {  //事件正在进行中
                SpecialEventMatchResult durationMatches = rule.durationMatches(status, recentData, calendar);
                if (!durationMatches.isMatched()) {
                    SpecialEventMatchResult result = rule.endMatches(status, recentData, calendar);
                    if (result.isMatched()) {
                        status.setStatus(2);   //设置为事件结束
                        status.setEndTime(result.getTime());
                        candidates.add(status);
                    } else if (rule.notMatchEndReset()) {
                        status.setStatus(0); //默认未开始
                    }
                }
            } else {
                SpecialEventMatchResult result = rule.startMatches(status, recentData, calendar);
                if (result.isMatched()) { //事件开始
                    if (context.isAnyActive(rule.getRequiresNotEventType())) //存在冲突事件，可能事件可能有重叠部分，暂时忽略
                        continue;
                    status.setStatus(1);
                    status.setStartTime(result.getTime());
                    candidates.add(status);
                } else {
                    status.setStatus(0); //默认未开始
                }
            }
            status.setUpdateTime(time);
        }
        return candidates;
    }

    public List<NotificationLog> evaluateNotify(SpecialEventContext context, List<UserInfo> userInfos, Date time) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(time);
        GroupEventStatus status = context.getEventStatus(SpecialEventType.NOTIFY.getCode());
        EventMeta eventMeta = status.getEventMetaData();  //获取通知状态
        List<NotificationLog> notificationLogs = new ArrayList<>();
        for (NotifyMinutesRule rule : ruleRegistry.getNotifyRules()) {
            String typeKey = rule.getNotifyType() + "";
            if (context.isAnyActive(rule.getRequiresNotEventType())) {//持续时间清空
                eventMeta.putDuration(typeKey, 0);
                continue;
            }
            //获取事件状态
            int lastDuration = eventMeta.getDuration(typeKey, 0);
            if (lastDuration > 0) {  //正在持续中的
                if (lastDuration >= rule.getMinSendMinutes()) {  //需要清空状态了
                    if (rule.getEndConditions().isEmpty()) {
                        boolean success = !rule.match(rule.getStartConditions(), time);
                        if (success) {
                            lastDuration = eventMeta.putDuration(typeKey, 0);
                        } else
                            lastDuration = eventMeta.addDuration(typeKey, 1);
                    } else {
                        boolean success = rule.match(rule.getEndConditions(), time);
                        if (success) {
                            lastDuration = eventMeta.putDuration(typeKey, 0);
                        } else
                            lastDuration = eventMeta.addDuration(typeKey, 1);
                    }
                } else {
                    boolean success = rule.match(rule.getStartConditions(), time);
                    if (success) {
                        lastDuration = eventMeta.addDuration(typeKey, 1);
                    } else {
                        lastDuration = eventMeta.putDuration(typeKey, 0);
                    }
                }
            }
            if (lastDuration == 0) {
                List<NotifyEventCondition> conditions = rule.getPreConditions().isEmpty() ? rule.getStartConditions() : rule.getPreConditions();
                boolean success = rule.match(conditions, time);
                if (success) {
                    lastDuration = eventMeta.putDuration(typeKey, 1);
                }
            }
            if (lastDuration == rule.getMinSendMinutes()) {
//                            // 当前时间
//                            long now = System.currentTimeMillis();
//                            long eventTime = time.getTime();
//                            if (now - eventTime < 30L * 60 * 1000) {
                List<UserInfo> validUsers = userInfos.stream()
                        .filter(u -> u.getDeviceType() != null)
                        .filter(u -> u.getDeviceType() == 4)
                        .filter(u -> StringUtils.isNotBlank(u.getDeviceToken()))
                        .collect(Collectors.toList());
                notificationLogs.addAll(rule.createNotificationLog(validUsers, status.getGroupId(), time));
            }
        }
        status.setUpdateTime(time);
        return notificationLogs;
    }

}
