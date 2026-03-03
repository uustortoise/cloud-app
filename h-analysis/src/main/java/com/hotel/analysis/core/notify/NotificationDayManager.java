package com.hotel.analysis.core.notify;

import com.hotel.analysis.core.notify.rule.NotifyDayRule;
import com.hotel.analysis.service.GroupDayReportService;
import com.hotel.analysis.service.NotificationLogService;
import com.hotel.common.utils.StringUtils;
import com.hotel.model.user.GroupDayReport;
import com.hotel.model.user.NotificationLog;
import com.hotel.model.user.UserInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class NotificationDayManager {

    @Autowired
    private GroupDayReportService groupDayReportService;
    @Autowired
    private NotificationLogService notificationLogService;

    private final List<NotifyDayRule> notifyDayRules;
    private final int maxOffsetDay;

    public NotificationDayManager(
            @Autowired(required = false) List<NotifyDayRule> notifyDayRules
    ) {
        this.notifyDayRules = notifyDayRules == null ? new ArrayList<>() : notifyDayRules;
        this.notifyDayRules.sort(Comparator.comparingInt(NotifyDayRule::getNotifyType));
        this.maxOffsetDay = getMaxOffsetDay();
    }

    public int getMaxOffsetDay() {
        return notifyDayRules.stream()
                .mapToInt(NotifyDayRule::offsetDay)
                .max()
                .orElse(0);
    }

    public List<NotificationLog> calculateDailyNotifies(List<UserInfo> users, GroupDayReport today) {
        List<NotificationLog> notificationLogs = new ArrayList<>();
        try {
            if (users != null) {
                List<UserInfo> validUsers = users.stream()
                        .filter(u -> u.getDeviceType() != null)
                        .filter(u -> u.getDeviceType() == 3)
                        .filter(u -> StringUtils.isNotBlank(u.getDeviceToken()))
                        .collect(Collectors.toList());
                List<GroupDayReport> history = groupDayReportService.selectHistoryByGroupId(today.getGroupId(), today.getDate(), maxOffsetDay);
                if (!validUsers.isEmpty()) {
                    for (NotifyDayRule rule : notifyDayRules) {
                        rule.evaluate(validUsers, today, history).ifPresent(notificationLogs::addAll);
                    }
                }
                if (!notificationLogs.isEmpty())
                    notificationLogService.saveOrUpdateBatch(notificationLogs);
            }
        } catch (Exception exception) {
            log.error("calculateDailyNotifies error", exception);
        }
        return notificationLogs;
    }

}
