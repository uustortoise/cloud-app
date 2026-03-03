package com.hotel.manage.user.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotel.common.utils.TimeUtils;
import com.hotel.manage.user.dao.mapper.DayIcopeMapper;
import com.hotel.manage.user.service.DayIcopeService;
import com.hotel.model.user.DayIcope;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@Slf4j
public class DayIcopeServiceImpl extends ServiceImpl<DayIcopeMapper, DayIcope>
        implements DayIcopeService {

    @Override
    public DayIcope getDayRangeAvgIcope(Integer groupId, Date endDate, int offset) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(endDate);
        calendar.add(Calendar.DAY_OF_MONTH, offset);
        Date startDate = calendar.getTime();
        return DayIcope.fromMap(baseMapper.selectAvgIcopeByGroupAndTimeRange(groupId, startDate, endDate));
    }

    @Override
    public List<DayIcope> listStepAvg(Integer groupId, Date startTime, Date endTime, int step) {
        return fillEmptyBuckets(baseMapper.selectStepAvg(groupId, startTime, endTime, step), startTime, endTime, step);
    }

    private List<DayIcope> fillEmptyBuckets(
            List<DayIcope> dbList,
            Date startTime,
            Date endTime,
            int step
    ) {
        long diffDays = TimeUtils.between(startTime, endTime);
        int bucketCount = (int) Math.ceil((double) diffDays / step);

        // idx -> 数据
        Map<Integer, DayIcope> map = new HashMap<>();
        for (DayIcope d : dbList) {
            map.put(d.getId(), d); // id = idx
        }

        List<DayIcope> result = new ArrayList<>(bucketCount);
        for (int i = 0; i < bucketCount; i++) {
            DayIcope d = map.get(i);
            if (d == null) {
                d = new DayIcope();
                d.setId(i);
//                d.setVision(0);
//                d.setAd8(0);
//                d.setSppb(0);
//                d.setMna(0);
//                d.setGds15(0);
//                d.setHearing(0);
            }
            result.add(d);
        }
        return result;
    }

}
