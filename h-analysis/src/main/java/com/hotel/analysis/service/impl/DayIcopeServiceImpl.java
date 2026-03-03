package com.hotel.analysis.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotel.analysis.dao.mapper.DayIcopeMapper;
import com.hotel.analysis.service.DayIcopeService;
import com.hotel.model.user.DayIcope;
import com.hotel.model.user.GroupDayEnvironment;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
@Slf4j
public class DayIcopeServiceImpl extends ServiceImpl<DayIcopeMapper, DayIcope>
        implements DayIcopeService {

    @Override
    public DayIcope getDyaIcope(Integer groupId, Date date) {
        LambdaQueryWrapper<DayIcope> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DayIcope::getGroupId, groupId);
        queryWrapper.eq(DayIcope::getTime, date);
        return baseMapper.selectOne(queryWrapper);
    }

}
