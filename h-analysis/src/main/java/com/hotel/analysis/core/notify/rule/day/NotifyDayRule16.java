package com.hotel.analysis.core.notify.rule.day;

import com.hotel.analysis.core.notify.rule.BaseDayRule;
import com.hotel.model.user.GroupDayReport;
import com.hotel.model.user.NotificationLog;
import com.hotel.model.user.UserInfo;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class NotifyDayRule16 extends BaseDayRule {

    @Override
    public int getNotifyType() {
        return 16;
    }

    @Override
    public int getLevel() {
        return 1;
    }

    @Override
    public int offsetDay() {
        return 0;
    }

    @Override
    public Optional<List<NotificationLog>>  evaluate(List<UserInfo> userInfo,
                                              GroupDayReport today,
                                              List<GroupDayReport> history) {
        if (getIntOrDefault(today, GroupDayReport::getKitchenCount, 0) > 0
                && getIntOrDefault(today, GroupDayReport::getHomeCount, 0) > 0) {
            return Optional.of(createNotificationLog(
                    userInfo, today,
                    "提示",
                    "在家有外出少用厨房煮食"
            ));
        }
        return Optional.empty();
    }

}
