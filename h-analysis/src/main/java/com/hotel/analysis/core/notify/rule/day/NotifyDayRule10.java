package com.hotel.analysis.core.notify.rule.day;

import com.hotel.analysis.core.notify.rule.BaseDayRule;
import com.hotel.model.user.GroupDayReport;
import com.hotel.model.user.NotificationLog;
import com.hotel.model.user.UserInfo;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class NotifyDayRule10 extends BaseDayRule {

    @Override
    public int getNotifyType() {
        return 10;
    }

    @Override
    public int getLevel() {
        return 1;
    }

    @Override
    public int offsetDay() {
        return 2;
    }

    @Override
    public Optional<List<NotificationLog>>  evaluate(List<UserInfo> userInfo,
                                              GroupDayReport today,
                                              List<GroupDayReport> history) {
        int matched = countMatch(today, history, report ->
                getIntOrDefault(report, GroupDayReport::getOutCount) == 0
        );
        if (matched >= offsetDay() + 1) {
            return Optional.of(createNotificationLog(
                    userInfo, today,
                    "提示",
                    "连续3天外出次数0次"
            ));
        }
        return Optional.empty();
    }

}
