package com.hotel.analysis.core.cache;

import com.hotel.model.user.GroupEventData;
import lombok.Data;

@Data
public class EventDataWindows {

    private GroupEventData lastData;

    public void addData(GroupEventData data) {
        lastData = data;
    }

}
