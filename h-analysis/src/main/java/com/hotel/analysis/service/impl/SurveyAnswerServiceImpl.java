package com.hotel.analysis.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotel.analysis.dao.mapper.SurveyAnswerMapper;
import com.hotel.analysis.service.SurveyAnswerService;
import com.hotel.model.user.SurveyAnswer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class SurveyAnswerServiceImpl extends ServiceImpl<SurveyAnswerMapper, SurveyAnswer> implements SurveyAnswerService {

    @Override
    public List<SurveyAnswer> selectLatestByUserAndQuestions(Integer userId, List<Integer> questionIds) {
        return baseMapper.selectLatestByUserAndQuestions(userId, questionIds);
    }
}
