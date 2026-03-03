package com.hotel.analysis.core.notify.rule;

import com.hotel.model.user.GroupDayReport;
import com.hotel.model.user.NotificationLog;
import com.hotel.model.user.UserInfo;

import java.util.List;
import java.util.Optional;

public interface NotifyDayRule {
    int getNotifyType();

    int getLevel();

    int offsetDay();

    Optional<List<NotificationLog>>  evaluate(List<UserInfo> userInfo, GroupDayReport today, List<GroupDayReport> history);
}
