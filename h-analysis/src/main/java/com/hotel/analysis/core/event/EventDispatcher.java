package com.hotel.analysis.core.event;

import com.hotel.analysis.service.GroupEventService;
import com.hotel.analysis.service.NotificationLogService;
import com.hotel.model.user.GroupEvent;
import com.hotel.model.user.GroupEventStatus;
import com.hotel.model.user.NotificationLog;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Component
public class EventDispatcher {

    @Autowired
    GroupEventService groupEventService;
    @Autowired
    NotificationLogService notificationLogService;

    public void dispatchEvent(SpecialEventContext context, List<GroupEventStatus> groupEventStatus, Date time) {
        ArrayList<GroupEvent> groupEvents = new ArrayList<>();
        if (groupEventStatus != null && !groupEventStatus.isEmpty()) {
            for (GroupEventStatus status : groupEventStatus) {
                if (status.getStatus() == 2) { //事件结束，记录完整事件状态
                    GroupEvent event = new GroupEvent();
                    event.setId(status.getId());
                    event.setGroupId(status.getGroupId());
                    event.setEventType(status.getEventType());
                    event.setStartTime(status.getStartTime());
                    event.setEndTime(status.getEndTime());
                    groupEvents.add(event);
                }
            }
        }
        if (!groupEvents.isEmpty())
            groupEventService.saveOrUpdateBatch(groupEvents);
        context.onDispatchEventStatusEnd();
    }

    public void dispatchNotify(SpecialEventContext context, List<NotificationLog> groupEventStatus, Date time) {
        if (groupEventStatus != null && !groupEventStatus.isEmpty()) {
            notificationLogService.saveOrUpdateBatch(groupEventStatus);  //直接保存
        }
        context.onDispatchEventStatusEnd();
    }

}
