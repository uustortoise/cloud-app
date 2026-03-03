package com.hotel.manage.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotel.manage.user.dao.mapper.SurveySummaryMapper;
import com.hotel.manage.user.service.SurveySummaryService;
import com.hotel.model.user.SurveySummary;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class SurveySummaryServiceImpl extends ServiceImpl<SurveySummaryMapper, SurveySummary> implements SurveySummaryService {
    @Override
    public SurveySummary getSummaryByUserId(Integer userId) {
        LambdaQueryWrapper<SurveySummary> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SurveySummary::getId, userId);
        return baseMapper.selectOne(queryWrapper);
    }
}
