package com.hotel.manage.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotel.manage.user.dao.mapper.GroupDayIndexMapper;
import com.hotel.manage.user.service.GroupDayIndexService;
import com.hotel.model.user.GroupDayIndex;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
@Slf4j
public class GroupDayIndexServiceImpl extends ServiceImpl<GroupDayIndexMapper, GroupDayIndex>
        implements GroupDayIndexService {

    @Override
    public List<GroupDayIndex> getGroupDayIndex(Integer groupId, Date startTime, Date endTime) {
        LambdaQueryWrapper<GroupDayIndex> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(GroupDayIndex::getGroupId, groupId);
        if (endTime != null) {
            queryWrapper.ge(GroupDayIndex::getDate, startTime);
            queryWrapper.le(GroupDayIndex::getDate, endTime);
        } else {
            queryWrapper.eq(GroupDayIndex::getDate, startTime);
        }
        queryWrapper.orderByAsc(GroupDayIndex::getDate);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public GroupDayIndex getAvgIndex(Integer groupId, Date start, Date end) {
        QueryWrapper<GroupDayIndex> qw = new QueryWrapper<>();
        qw.select("AVG(i_sleep) AS i_sleep",
                        "AVG(i_motion) AS i_motion",
                        "AVG(i_toilet) AS i_toilet",
                        "AVG(i_environment) AS i_environment"
                )
                .eq("group_id", groupId)
                .between("date", start, end);
        return baseMapper.selectOne(qw);
    }

    @Override
    public GroupDayIndex getLastBefore(Integer groupId, Date endTime) {
        LambdaQueryWrapper<GroupDayIndex> qw = new LambdaQueryWrapper<>();
        qw.eq(GroupDayIndex::getGroupId, groupId)
                .le(GroupDayIndex::getDate, endTime)
                .orderByDesc(GroupDayIndex::getDate)
                .last("LIMIT 1");

        return baseMapper.selectOne(qw);
    }

}
