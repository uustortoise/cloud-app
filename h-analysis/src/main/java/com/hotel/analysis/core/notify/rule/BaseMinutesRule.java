package com.hotel.analysis.core.notify.rule;

import com.hotel.analysis.core.condition.NotifyEventCondition;
import com.hotel.model.user.NotificationLog;
import com.hotel.model.user.UserInfo;
import lombok.Data;

import java.util.*;

@Data
public class BaseMinutesRule implements NotifyMinutesRule {

    int notifyType;
    String title;
    String content;
    Set<Integer> notEventType;
    ArrayList<NotifyEventCondition> preStartCondition;
    ArrayList<NotifyEventCondition> startCondition;
    ArrayList<NotifyEventCondition> endTimeCondition;
    boolean ignoreStart = true;  //不管开始结束，都要计算全部条件
    int minDurationMinutes = 0;  //最小持续分钟

    public BaseMinutesRule(int notifyType, int minDurationMinutes) {
        this.notifyType = notifyType;
        this.title = "";
        this.content = "";
        this.minDurationMinutes = minDurationMinutes;
        this.preStartCondition = new ArrayList<>();
        this.startCondition = new ArrayList<>();
        this.endTimeCondition = new ArrayList<>();
        this.notEventType = new HashSet<>();
    }

    public List<NotificationLog> createNotificationLog(List<UserInfo> userInfo, int groupId, String title, String content, Date date) {
        List<NotificationLog> notificationLogs = new ArrayList<>();
        for (UserInfo u : userInfo) {
            NotificationLog notificationLog = new NotificationLog();
            notificationLog.setUserId(u.getUserId());
            notificationLog.setChannel(u.getDeviceType());
            notificationLog.setGroupId(groupId);
            notificationLog.setLevel(getLevel());
            notificationLog.setType(getNotifyType());
            notificationLog.setCreatedAt(date);
            notificationLog.setTitle(title);
            notificationLog.setContent(content);
            notificationLog.setStatus(0);
            notificationLogs.add(notificationLog);
        }
        return notificationLogs;
    }

    @Override
    public int getLevel() {
        return 0;
    }

    @Override
    public int getMinSendMinutes() {
        return minDurationMinutes;
    }

    @Override
    public Set<Integer> getRequiresNotEventType() {
        return notEventType;
    }

    @Override
    public List<NotifyEventCondition> getPreConditions() {
        return preStartCondition;
    }

    @Override
    public List<NotifyEventCondition> getStartConditions() {
        return startCondition;
    }

    @Override
    public List<NotifyEventCondition> getEndConditions() {
        return endTimeCondition;
    }

    @Override
    public boolean match(List<NotifyEventCondition> conditions, Date time) {
        for (NotifyEventCondition condition : conditions) {
            if (!condition.evaluateCurrentMinute(time.getTime())) {
                return false;
            }
        }
        return true;
    }

    @Override
    public List<NotificationLog> createNotificationLog(List<UserInfo> userInfo, int groupId, Date date) {
        return createNotificationLog(userInfo, groupId, title, content, date);
    }

}
