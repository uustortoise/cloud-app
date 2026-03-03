package com.hotel.manage.user.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.hotel.manage.user.dao.mapper.SurveyMapper;
import com.hotel.manage.user.service.SurveyService;
import com.hotel.model.response.code.CommonCode;
import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.Survey;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class SurveyServiceImpl extends ServiceImpl<SurveyMapper, Survey> implements SurveyService {

    @Override
    public ResponseResult<QueryResult<Survey>> queryList(Integer pageNum, Integer size, Survey survey) {
        QueryResult<Survey> queryResult = new QueryResult<>();
        try (Page<Survey> page = PageHelper.startPage(pageNum, size)) {
            List<Survey> list = baseMapper.selectByCondition(survey);
            queryResult.setTotal(page.getTotal());
            queryResult.setDataList(list);
        }
        return new ResponseResult<>(CommonCode.SUCCESS, queryResult);
    }

    @Override
    public ResponseResult<Object> addSurvey(Survey survey) {
        if (baseMapper.insertSelective(survey) > 0) {
            return new ResponseResult<>(CommonCode.SUCCESS);
        }
        return new ResponseResult<>(CommonCode.FAIL);
    }

    @Override
    public ResponseResult<Object> updateSurvey(Survey survey) {
        if (baseMapper.updateSelective(survey) > 0) {
            return new ResponseResult<>(CommonCode.SUCCESS);
        }
        return new ResponseResult<>(CommonCode.FAIL);
    }

    @Override
    public ResponseResult<Object> deleteSurvey(Survey survey) {
        return new ResponseResult<>(CommonCode.FAIL);
    }

}
