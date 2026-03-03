package com.hotel.manage.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.SurveyAnswer;
import feign.Param;

import java.util.List;

public interface SurveyAnswerService extends IService<SurveyAnswer> {
    ResponseResult<QueryResult<SurveyAnswer>> queryList(Integer pageNum, Integer size, SurveyAnswer surveyAnswer);

    ResponseResult<Object> userHasSurvey(Integer userId, Integer surveyId);

    boolean addSurveyAnswer(Integer userId, List<SurveyAnswer> surveyAnswerList);

    ResponseResult<Object> getSurveyAnswer(Integer userId, List<Integer> surveyIdList, List<Integer> questionIdList);

    ResponseResult<Object> deleteSurveyAnswer(Integer userId, List<Integer> surveyIdList);

    List<SurveyAnswer> selectLatestByUserAndQuestions(
            @Param("userId") Integer userId,
            @Param("questionIds") List<Integer> questionIds
    );
}
