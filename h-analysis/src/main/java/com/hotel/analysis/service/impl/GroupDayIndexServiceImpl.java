package com.hotel.analysis.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotel.analysis.dao.mapper.GroupDayIndexMapper;
import com.hotel.analysis.service.GroupDayIndexService;
import com.hotel.model.user.GroupDayIndex;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
@Slf4j
public class GroupDayIndexServiceImpl extends ServiceImpl<GroupDayIndexMapper, GroupDayIndex>
        implements GroupDayIndexService {
    @Override
    public GroupDayIndex getGroupDayIndex(Integer groupId, Date date) {
        LambdaQueryWrapper<GroupDayIndex> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(GroupDayIndex::getGroupId, groupId);
        queryWrapper.eq(GroupDayIndex::getDate, date);
        return baseMapper.selectOne(queryWrapper);
    }
}
