package com.hotel.manage.user.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hotel.model.user.SurveyQuestion;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface SurveyQuestionMapper extends BaseMapper<SurveyQuestion> {
    List<SurveyQuestion> selectByCondition(SurveyQuestion surveyQuestion);

    int insertSelective(SurveyQuestion surveyQuestion);

    int updateSelective(SurveyQuestion surveyQuestion);
}
