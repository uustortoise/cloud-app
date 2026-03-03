package com.hotel.analysis.core.notify.rule;

import com.hotel.analysis.core.condition.NotifyEventCondition;
import com.hotel.model.user.NotificationLog;
import com.hotel.model.user.UserInfo;

import java.util.Date;
import java.util.List;
import java.util.Set;

public interface NotifyMinutesRule {
    int getNotifyType();

    int getLevel();

    int getMinSendMinutes();

    Set<Integer> getRequiresNotEventType();

    List<NotifyEventCondition> getPreConditions();

    List<NotifyEventCondition> getStartConditions();

    List<NotifyEventCondition> getEndConditions();

    boolean match(List<NotifyEventCondition> conditions, Date time);

    List<NotificationLog> createNotificationLog(List<UserInfo> userInfo, int groupId, Date date);
}
