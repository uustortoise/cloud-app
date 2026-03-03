package com.hotel.analysis.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.SurveyAnswer;
import com.hotel.model.user.SurveySummary;
import feign.Param;

import java.util.List;

public interface SurveyAnswerService extends IService<SurveyAnswer> {
    List<SurveyAnswer> selectLatestByUserAndQuestions(
            @Param("userId") Integer userId,
            @Param("questionIds") List<Integer> questionIds
    );
}
