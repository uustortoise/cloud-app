package com.hotel.analysis.core.notify.rule;

import com.hotel.model.user.GroupDayReport;
import com.hotel.model.user.NotificationLog;
import com.hotel.model.user.UserInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

abstract public class BaseDayRule implements NotifyDayRule {

    public List<NotificationLog> createNotificationLog(List<UserInfo> userInfo, GroupDayReport today, String title, String content) {
        List<NotificationLog> notificationLogs = new ArrayList<>();
        for (UserInfo u : userInfo) {
            NotificationLog notificationLog = new NotificationLog();
            notificationLog.setUserId(u.getUserId());
            notificationLog.setChannel(u.getDeviceType());
            notificationLog.setGroupId(today.getGroupId());
            notificationLog.setLevel(getLevel());
            notificationLog.setType(getNotifyType());
            notificationLog.setCreatedAt(today.getDate());
            notificationLog.setTitle(title);
            notificationLog.setContent(content);
            notificationLog.setStatus(0);
            notificationLogs.add(notificationLog);
        }
        return notificationLogs;
    }

    /**
     * 统计 today + history 中满足某个条件的天数
     *
     * @param today     当天的报告
     * @param history   前 offsetDay 天的报告（固定长度）
     * @param predicate 条件判定
     * @return 满足条件的天数
     */
    protected int countMatch(GroupDayReport today,
                             List<GroupDayReport> history,
                             Predicate<GroupDayReport> predicate) {
        int count = 0;
        if (predicate.test(today)) {
            count++;
        }
        if (history != null) {
            for (GroupDayReport report : history) {
                if (predicate.test(report)) {
                    count++;
                }
            }
        }
        return count;
    }

    protected int getIntOrDefault(GroupDayReport report, Function<GroupDayReport, Integer> getter) {
        return getIntOrDefault(report, getter, 0);
    }

    protected int getIntOrDefault(GroupDayReport report, Function<GroupDayReport, Integer> getter, int defaultVale) {
        if (report == null) return defaultVale;
        Integer val = getter.apply(report);
        return val == null ? defaultVale : val;
    }

}
