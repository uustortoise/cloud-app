package com.hotel.manage.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.Survey;
import com.hotel.model.user.SurveyQuestion;

public interface SurveyService extends IService<Survey> {
    ResponseResult<QueryResult<Survey>> queryList(Integer pageNum, Integer size, Survey survey);

    ResponseResult<Object> addSurvey(Survey survey);

    ResponseResult<Object> updateSurvey(Survey survey);

    ResponseResult<Object> deleteSurvey(Survey survey);
}
