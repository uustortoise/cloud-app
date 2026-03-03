package com.hotel.manage.user.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.hotel.common.exception.ExceptionCast;
import com.hotel.manage.user.dao.mapper.SurveyQuestionMapper;
import com.hotel.manage.user.service.SurveyQuestionService;
import com.hotel.model.response.code.CommonCode;
import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.SurveyQuestion;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class SurveyQuetionServiceImpl extends ServiceImpl<SurveyQuestionMapper, SurveyQuestion>
        implements SurveyQuestionService {

    @Override
    public ResponseResult<QueryResult<SurveyQuestion>> queryList(Integer pageNum, Integer size, SurveyQuestion surveyQuestion) {
        QueryResult<SurveyQuestion> queryResult = new QueryResult<>();
        try (Page<SurveyQuestion> page = PageHelper.startPage(pageNum, size)) {
            List<SurveyQuestion> list = baseMapper.selectByCondition(surveyQuestion);
            queryResult.setTotal(page.getTotal());
            queryResult.setDataList(list);
        }
        return new ResponseResult<>(CommonCode.SUCCESS, queryResult);
    }

    @Override
    public ResponseResult<Object> addSurveyQuestion(SurveyQuestion surveyQuestion) {
        int i = baseMapper.insertSelective(surveyQuestion);
        if (i != 1) {
            ExceptionCast.cast(CommonCode.FAIL);
        }
        return new ResponseResult<>(CommonCode.SUCCESS, surveyQuestion);
    }

    @Override
    public ResponseResult<Object> updateSurveyQuestion(SurveyQuestion surveyQuestion) {
        int i = baseMapper.updateSelective(surveyQuestion);
        if (i != 1) {
            ExceptionCast.cast(CommonCode.FAIL);
        }
        return new ResponseResult<>(CommonCode.SUCCESS);
    }

    @Override
    public ResponseResult<Object> deleteSurveyQuestion(SurveyQuestion surveyQuestion) {
        return new ResponseResult<>(CommonCode.FAIL);
    }

}
