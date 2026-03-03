package com.hotel.manage.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.SurveyQuestion;

public interface SurveyQuestionService extends IService<SurveyQuestion> {
    ResponseResult<QueryResult<SurveyQuestion>> queryList(Integer pageNum, Integer size, SurveyQuestion surveyQuestion);

    ResponseResult<Object> addSurveyQuestion(SurveyQuestion surveyQuestion);

    ResponseResult<Object> updateSurveyQuestion(SurveyQuestion surveyQuestion);

    ResponseResult<Object> deleteSurveyQuestion(SurveyQuestion surveyQuestion);
}
