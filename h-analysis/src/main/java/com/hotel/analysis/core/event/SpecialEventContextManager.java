package com.hotel.analysis.core.event;

import com.hotel.analysis.service.GroupEventStatusService;
import com.hotel.common.utils.TimeUtils;
import com.hotel.model.EventMeta;
import com.hotel.model.user.GroupEventStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class SpecialEventContextManager {

    @Autowired
    private GroupEventStatusService groupEventStatusService;

    public SpecialEventContext loadContext(Integer groupId, Calendar startCalendar) {
        SpecialEventContext ctx = new SpecialEventContext(groupId);
        Map<Integer, GroupEventStatus> map = ctx.getGroupEventStatusMap();
        List<GroupEventStatus> list = groupEventStatusService.listByGroupId(groupId);
        //清理大于开始时间的事件缓存
        groupEventStatusService.removeByTime(groupId, startCalendar.getTime());
        //获取上一分钟时间，因为开始分钟是最后一次时间的下一分钟，所以减1分钟
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(startCalendar.getTime());
        calendar.add(Calendar.MINUTE, -1);
        Date preDate = calendar.getTime();
        List<GroupEventStatus> needDelete = new ArrayList<>();
        if (list != null && !list.isEmpty()) {
            for (GroupEventStatus status : list) {
                //最后一次更新时间不匹配，所以明状态失效了，需要删除
                if (TimeUtils.isSameMinute(status.getUpdateTime(), preDate)) {
                    status.setEventMetaData(EventMeta.fromJson(status.getMetaData()));
                    map.put(status.getEventType(), status);
                } else {
                    needDelete.add(status);
                }
            }
        }
        //清理无效缓存
        if (!needDelete.isEmpty())
            groupEventStatusService.removeBatchByIds(needDelete);
        return ctx;
    }

    public void saveContext(SpecialEventContext context) {
        for (GroupEventStatus status : context.getGroupEventStatusMap().values()) {
            EventMeta meta = status.getEventMetaData();
            if (meta == null) {
                meta = new EventMeta();
            }
            status.setMetaData(meta.toJson());
        }
        groupEventStatusService.saveOrUpdateBatch(context.getGroupEventStatusMap().values());
    }

}
