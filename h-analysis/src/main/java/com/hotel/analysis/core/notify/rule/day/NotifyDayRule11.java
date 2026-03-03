package com.hotel.analysis.core.notify.rule.day;

import com.hotel.analysis.core.notify.rule.BaseDayRule;
import com.hotel.model.user.GroupDayReport;
import com.hotel.model.user.NotificationLog;
import com.hotel.model.user.UserInfo;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class NotifyDayRule11 extends BaseDayRule {

    @Override
    public int getNotifyType() {
        return 11;
    }

    @Override
    public int getLevel() {
        return 1;
    }

    @Override
    public int offsetDay() {
        return 1;
    }

    @Override
    public Optional<List<NotificationLog>> evaluate(List<UserInfo> userInfo,
                                                    GroupDayReport today,
                                                    List<GroupDayReport> history) {
        int matched = countMatch(today, history, report ->
                getIntOrDefault(report, GroupDayReport::getOutCount) == 0
        );
        if (matched == offsetDay() + 1) {
            return Optional.of(createNotificationLog(
                    userInfo, today,
                    "提示",
                    "连续2天外出次数0次"
            ));
        }
        return Optional.empty();
    }

}
