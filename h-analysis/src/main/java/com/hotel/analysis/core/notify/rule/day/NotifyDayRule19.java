package com.hotel.analysis.core.notify.rule.day;

import com.hotel.analysis.core.notify.rule.BaseDayRule;
import com.hotel.model.user.GroupDayReport;
import com.hotel.model.user.NotificationLog;
import com.hotel.model.user.UserInfo;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class NotifyDayRule19 extends BaseDayRule {

    @Override
    public int getNotifyType() {
        return 19;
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
    public Optional<List<NotificationLog>>  evaluate(List<UserInfo> userInfo,
                                              GroupDayReport today,
                                              List<GroupDayReport> history) {
        int matched = countMatch(today, history, report ->
                getIntOrDefault(report, GroupDayReport::getOutCount) == 0
        );
        int matched2 = countMatch(today, history, report ->
                getIntOrDefault(report, GroupDayReport::getToiletUseCount) <= 0
        );

        if (matched >= offsetDay() + 1 && matched2 <= offsetDay() + 1) {
            return Optional.of(createNotificationLog(
                    userInfo, today,
                    "提示",
                    "沒有外出2天及沒有使用洗手间"
            ));
        }
        return Optional.empty();
    }

}
