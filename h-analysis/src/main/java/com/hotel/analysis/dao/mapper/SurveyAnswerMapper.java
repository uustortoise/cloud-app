package com.hotel.analysis.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hotel.model.user.Survey;
import com.hotel.model.user.SurveyAnswer;
import feign.Param;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface SurveyAnswerMapper extends BaseMapper<SurveyAnswer> {
    List<SurveyAnswer> selectLatestByUserAndQuestions(@Param("userId") Integer userId
            , @Param("questionIds") List<Integer> questionIds);
}
