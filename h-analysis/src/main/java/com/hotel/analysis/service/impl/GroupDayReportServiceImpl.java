package com.hotel.analysis.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotel.analysis.dao.mapper.GroupDayReportMapper;
import com.hotel.analysis.service.GroupDayReportService;
import com.hotel.common.utils.TimeUtils;
import com.hotel.model.user.GroupDayReport;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class GroupDayReportServiceImpl extends ServiceImpl<GroupDayReportMapper, GroupDayReport>
        implements GroupDayReportService {
    @Override
    public GroupDayReport getGroupDayReport(Integer groupId, Date date) {
        LambdaQueryWrapper<GroupDayReport> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(GroupDayReport::getGroupId, groupId);
        queryWrapper.eq(GroupDayReport::getDate, date);
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public List<GroupDayReport> selectHistoryByGroupId(Integer groupId, Date startTime, int offsetDay) {
        Date realStart = addDays(startTime, -1);
        Date end = addDays(realStart, -offsetDay + 1);
        List<GroupDayReport> dbList = baseMapper.selectList(
                new LambdaQueryWrapper<GroupDayReport>()
                        .eq(GroupDayReport::getGroupId, groupId)
                        .between(GroupDayReport::getDate, end, realStart)
        );

        Map<String, GroupDayReport> map = dbList.stream()
                .collect(Collectors.toMap(
                        r -> formatDate(r.getDate()),
                        r -> r
                ));

        List<GroupDayReport> result = new ArrayList<>();

        for (int i = 1; i <= offsetDay; i++) {
            Date targetDay = addDays(startTime, -i);
            String key = formatDate(targetDay);
            result.add(map.getOrDefault(key, null));
        }
        return result;
    }

    @Override
    public List<GroupDayReport> selectHistoryByGroupId(
            Integer groupId,
            Date startTime,
            Date endTime
    ) {

        if (groupId == null || startTime == null || endTime == null) {
            return Collections.emptyList();
        }

        if (startTime.after(endTime)) {
            Date tmp = startTime;
            startTime = endTime;
            endTime = tmp;
        }

        Date start = TimeUtils.setToDayStart(startTime);
        Date end = TimeUtils.setToDayEnd(endTime);

        return baseMapper.selectList(
                new LambdaQueryWrapper<GroupDayReport>()
                        .eq(GroupDayReport::getGroupId, groupId)
                        .between(GroupDayReport::getDate, start, end)
                        .orderByAsc(GroupDayReport::getDate)
        );
    }

    @Override
    public int removeGroupDayReport(Integer groupId, Date startTime, Date endTime) {
        LambdaQueryWrapper<GroupDayReport> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(GroupDayReport::getGroupId, groupId);
        queryWrapper.ge(GroupDayReport::getDate, startTime);
        queryWrapper.le(GroupDayReport::getDate, endTime);
        return baseMapper.delete(queryWrapper);
    }

    private Date addDays(Date date, int days) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.DATE, days);
        return cal.getTime();
    }

    private static final SimpleDateFormat DAY_FMT = new SimpleDateFormat("yyyy-MM-dd");

    private String formatDate(Date date) {
        return DAY_FMT.format(date);
    }

}
