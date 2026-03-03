package com.hotel.manage.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.hotel.manage.user.dao.mapper.SurveyAnswerMapper;
import com.hotel.manage.user.service.SurveyAnswerService;
import com.hotel.model.response.code.CommonCode;
import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.SurveyAnswer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
public class SurveyAnswerServiceImpl extends ServiceImpl<SurveyAnswerMapper, SurveyAnswer> implements SurveyAnswerService {

    @Override
    public ResponseResult<QueryResult<SurveyAnswer>> queryList(Integer pageNum, Integer size, SurveyAnswer surveyAnswer) {
        QueryResult<SurveyAnswer> queryResult = new QueryResult<>();
        try (Page<SurveyAnswer> page = PageHelper.startPage(pageNum, size)) {
            List<SurveyAnswer> list = baseMapper.selectByCondition(surveyAnswer);
            queryResult.setTotal(page.getTotal());
            queryResult.setDataList(list);
        }
        return new ResponseResult<>(CommonCode.SUCCESS, queryResult);
    }

    @Override
    public ResponseResult<Object> userHasSurvey(Integer userId, Integer surveyId) {
        QueryWrapper<SurveyAnswer> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.eq("survey_id", surveyId);
        return new ResponseResult<>(CommonCode.SUCCESS, baseMapper.selectCount(queryWrapper));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addSurveyAnswer(Integer userId, List<SurveyAnswer> surveyAnswerList) {
        return saveBatch(surveyAnswerList);
    }

    @Override
    public ResponseResult<Object> getSurveyAnswer(Integer userId, List<Integer> surveyIdList, List<Integer> questionIdList) {
        QueryWrapper<SurveyAnswer> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        if (surveyIdList != null && !surveyIdList.isEmpty()) {
            queryWrapper.in("survey_id", surveyIdList);
        }
        if (questionIdList != null && !questionIdList.isEmpty()) {
            queryWrapper.in("question_id", questionIdList);
        }
        List<SurveyAnswer> list = baseMapper.selectList(queryWrapper);
        return new ResponseResult<>(CommonCode.SUCCESS, list);
    }

    @Override
    public ResponseResult<Object> deleteSurveyAnswer(Integer userId, List<Integer> surveyIdList) {
        QueryWrapper<SurveyAnswer> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        if (surveyIdList != null && !surveyIdList.isEmpty()) {
            queryWrapper.in("survey_id", surveyIdList);
        }
        int count = baseMapper.delete(queryWrapper);
        return new ResponseResult<>(CommonCode.SUCCESS, count);
    }

    @Override
    public List<SurveyAnswer> selectLatestByUserAndQuestions(Integer userId, List<Integer> questionIds) {
        return baseMapper.selectLatestByUserAndQuestions(userId, questionIds);
    }

}
