package com.hotel.manage.user.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hotel.model.user.Survey;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface SurveyMapper extends BaseMapper<Survey> {
    List<Survey> selectByCondition(Survey survey);

    int insertSelective(Survey survey);

    int updateSelective(Survey survey);
}
