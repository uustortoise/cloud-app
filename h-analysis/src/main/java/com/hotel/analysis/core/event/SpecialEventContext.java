package com.hotel.analysis.core.event;

import com.hotel.model.EventMeta;
import com.hotel.model.user.GroupEventStatus;
import lombok.Data;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Data
public class SpecialEventContext {

    private Integer groupId;
    private Map<Integer, GroupEventStatus> groupEventStatusMap;

    public SpecialEventContext(Integer groupId) {
        this.groupId = groupId;
        this.groupEventStatusMap = new HashMap<>();
    }

    public boolean isAnyActive(Set<Integer> requiresNotState) {
        for (GroupEventStatus status : groupEventStatusMap.values()) {
            if (requiresNotState.contains(status.getEventType()) && status.getStatus() == 1) {
                return true;
            }
        }
        return false;
    }

    public GroupEventStatus getEventStatus(Integer eventType) {
        GroupEventStatus data = groupEventStatusMap.get(eventType);
        if (data == null) {
            data = new GroupEventStatus();
            data.setGroupId(groupId);
            data.setEventType(eventType);
            data.setStatus(0);
            data.setEventMetaData(new EventMeta());
            groupEventStatusMap.put(eventType, data);
        }
        return data;
    }

    public void onDispatchEventStatusEnd() {
        for (GroupEventStatus status : groupEventStatusMap.values()) {
            if (status.getStatus() == 2) {   //清理结束的事件
                status.setStatus(0);
            }
        }
    }

}
