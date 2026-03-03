package com.hotel.analysis.core.notify.rule.day;

import com.hotel.analysis.core.notify.rule.BaseDayRule;
import com.hotel.model.user.GroupDayReport;
import com.hotel.model.user.NotificationLog;
import com.hotel.model.user.UserInfo;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class NotifyDayRule9 extends BaseDayRule {

    @Override
    public int getNotifyType() {
        return 9;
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
    public Optional<List<NotificationLog>>  evaluate(List<UserInfo> userInfo, GroupDayReport today, List<GroupDayReport> history) {
        if (today.getOutCount() != null && today.getOutTime() != null
                && today.getOutCount() > 0 && today.getOutTime() >= 60) {
            return Optional.of(createNotificationLog(userInfo, today, "提示", "有外出及时间正常"));
        }
        return Optional.empty();
    }

}
