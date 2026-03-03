package com.hotel.manage.user.controller;

import com.alibaba.fastjson.JSON;
import com.hotel.api.user.SurveyControllerApi;
import com.hotel.manage.user.service.SurveyAnswerService;
import com.hotel.manage.user.service.SurveyQuestionService;
import com.hotel.manage.user.service.SurveyService;
import com.hotel.manage.user.service.SurveySummaryService;
import com.hotel.model.response.code.CommonCode;
import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.Survey;
import com.hotel.model.user.SurveyAnswer;
import com.hotel.model.user.SurveyQuestion;
import com.hotel.model.user.SurveySummary;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Slf4j
@RestController
public class SurveyController implements SurveyControllerApi {

    @Autowired
    private SurveyService surveyService;
    @Autowired
    private SurveyAnswerService surveyAnswerService;
    @Autowired
    private SurveyQuestionService surveyQuestionService;
    @Autowired
    private SurveySummaryService surveySummaryService;
    @Autowired
    private RestTemplate restTemplate;

    @Override
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('survey:list')")
    @GetMapping("/survey/list")
    public ResponseResult<QueryResult<Survey>> listSurvey(Integer pageNum, Integer size, Survey data) {
        log.info(">>>>>> 入参[查询Survey列表] :  Survey = {}", JSON.toJSONString(data));
        return surveyService.queryList(pageNum, size, data);
    }

    @Override
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('survey:list')")
    @GetMapping("/survey/question/list")
    public ResponseResult<QueryResult<SurveyQuestion>> listSurveyQuestion(Integer pageNum, Integer size, SurveyQuestion data) {
        log.info(">>>>>> 入参[查询SurveyQuestion列表] :  SurveyQuestion = {}", JSON.toJSONString(data));
        return surveyQuestionService.queryList(pageNum, size, data);
    }

    @Override
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('survey:list')")
    @GetMapping("/survey/answer/list")
    public ResponseResult<QueryResult<SurveyAnswer>> listSurveyAnswer(Integer pageNum, Integer size, SurveyAnswer data) {
        log.info(">>>>>> 入参[查询SurveyAnswer列表] :  SurveyAnswer = {}", JSON.toJSONString(data));
        return surveyAnswerService.queryList(pageNum, size, data);
    }

    @Override
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('survey:add')")
    @PostMapping("/survey")
    public ResponseResult<Object> addSurvey(HttpServletRequest request, Survey survey) {
        log.info(">>>>>> 入参[Survey新增] : survey = {}", survey);
        if (survey == null || !StringUtils.hasLength(survey.getSurveyName())) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }
        return surveyService.addSurvey(survey);
    }

    @Override
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('survey:update')")
    @PutMapping("/survey")
    public ResponseResult<Object> updateSurvey(HttpServletRequest request, Survey survey) {
        log.info(">>>>>> 入参[Survey更新] : survey = {}", survey);
        if (survey == null || survey.getId() == null) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }
        return surveyService.updateSurvey(survey);
    }

    @Override
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('survey:add')")
    @PostMapping("/survey/question")
    public ResponseResult<Object> addSurveyQuestion(HttpServletRequest request, SurveyQuestion question) {
        log.info(">>>>>> 入参[SurveyQuestion新增] : SurveyQuestion = {}", question);
        if (question == null || !StringUtils.hasLength(question.getDescription())) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }
        return surveyQuestionService.addSurveyQuestion(question);
    }

    @Override
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('survey:update')")
    @PutMapping("/survey/question")
    public ResponseResult<Object> updateSurveyQuestion(HttpServletRequest request, SurveyQuestion question) {
        log.info(">>>>>> 入参[SurveyQuestion更新] : SurveyQuestion = {}", question);
        if (question == null || question.getId() == null) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }
        return surveyQuestionService.updateSurveyQuestion(question);
    }

    @Override
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('survey:delete')")
    @DeleteMapping("/survey/question/{questionId}")
    public ResponseResult<Object> deleteSurveyQuestion(HttpServletRequest request, @PathVariable("questionId") Integer questionId) {
        log.info(">>>>>> 入参[SurveyQuestion删除] : QuestionId = {}", questionId);
        SurveyQuestion surveyQuestion = surveyQuestionService.getById(questionId);
        if (surveyQuestion == null) {
            return new ResponseResult<>(CommonCode.SUCCESS);
        }
        return surveyQuestionService.deleteSurveyQuestion(surveyQuestion);
    }

    @GetMapping("/survey/{surveyId}")
    public ResponseResult<Object> userHasSurvey(HttpServletRequest request, @PathVariable("surveyId") Integer surveyId) {
        Integer userId = (Integer) request.getAttribute("userId");
        log.info(">>>>>> 入参[Survey是否填写] : userId = {}, surveyId = {}", userId, surveyId);
        if (userId == null || surveyId == null) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }
        return surveyAnswerService.userHasSurvey(userId, surveyId);
    }

    @Override
    @GetMapping("/survey/{surveyId}/config")
    public ResponseResult<Object> getSurveyConfig(HttpServletRequest request, @PathVariable Integer surveyId, @RequestParam(required = false) String lang) {
        if (lang == null) {
            lang = "";
        } else {
            lang = "_" + lang;
        }
        ResponseEntity<String> result;
        try {
            try {
                result = restTemplate.exchange(String.format("https://dl.willh.cn/survey/%s%s.min.json", surveyId, lang), HttpMethod.GET, new HttpEntity<>(null, null)
                        , String.class);
            } catch (Exception ignored) {
                result = restTemplate.exchange(String.format("https://dl.willh.cn/survey/%s.min.json", surveyId), HttpMethod.GET, new HttpEntity<>(null, null)
                        , String.class);
            }
            return new ResponseResult<>(CommonCode.SUCCESS, result.getBody());
        } catch (Exception exp) {
            return new ResponseResult<>(CommonCode.FAIL);
        }
    }

    @Override
    @PostMapping("/survey/answers")
    @Transactional(rollbackFor = Exception.class)
    public ResponseResult<Object> addSurveyAnswer(HttpServletRequest request, @RequestBody String answers) {
        Date time = new Date(System.currentTimeMillis());
        Integer userId = (Integer) request.getAttribute("userId");
        log.info(">>>>>> 入参[Survey提交答案] : userId = {}, answers = {}", userId, answers);
        if (userId == null || !StringUtils.hasLength(answers)) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }
        JSONArray array;
        try {
            array = new JSONArray(answers);
        } catch (Exception e) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }

        SurveySummary surveySummary = new SurveySummary();
        SurveySummary oldSurveySummary = surveySummaryService.getSummaryByUserId(userId);
        if (oldSurveySummary != null) {   //暂时只保存一个,取旧的ID覆盖
            surveySummary.setId(oldSurveySummary.getId());
        }
        surveySummary.setUserId(userId);
        surveySummary.setUpdateAt(time);

        List<SurveyAnswer> answerList = new ArrayList<>();
//        List<Integer> surveyIdList = new ArrayList<>()
        for (int i = 0; i < array.length(); i++) {
            try {
                JSONObject answer = array.getJSONObject(i);
                int surveyId = answer.optInt("surveyId", 0);
                int questionId = answer.optInt("questionId", 0);
                if (surveyId == 0 || questionId == 0 || !(answer.has("value") || answer.has("key"))) {
                    continue;
                }
                SurveyAnswer surveyAnswer = new SurveyAnswer();
                surveyAnswer.setCreatedAt(time);
                surveyAnswer.setUserId(userId);
                surveyAnswer.setSurveyId(surveyId);
                surveyAnswer.setQuestionId(questionId);
                if (answer.has("value")) {
                    surveyAnswer.setValue(answer.optString("value", null));
                }
                if (answer.has("key")) {
                    surveyAnswer.setKey(answer.getInt("key"));
                }
                if (questionId == -1 && answer.has("key")) {
                    int value = answer.getInt("key");
                    switch (surveyId) {
                        case 1:  //总分不记录
                            break;
                        case 3:
                            surveySummary.setVision(value);
                            break;
                        case 4:
                            surveySummary.setAd8(value);
                            break;
                        case 5:
                            surveySummary.setSppb(value);
                            break;
                        case 6:
                            surveySummary.setMna(value);
                            break;
                        case 7:
                            surveySummary.setGds15(value);
                            break;
                        case 8:
                            surveySummary.setHearing(value);
                            break;
                    }
                }
//                surveyIdList.add(surveyId);
                answerList.add(surveyAnswer);
            } catch (Exception ignored) {
            }
        }
        if (answers.isEmpty()) {
            return new ResponseResult<>(CommonCode.FAIL);
        }
//        surveyAnswerService.deleteSurveyAnswer(userId, surveyIdList);//不再删除旧的问卷
        if (surveyAnswerService.addSurveyAnswer(userId, answerList)) {
            surveySummaryService.saveOrUpdate(surveySummary);
            return new ResponseResult<>(CommonCode.SUCCESS);
        }
        return new ResponseResult<>(CommonCode.FAIL);
    }

    @Override
    @GetMapping("/survey/answers")
    public ResponseResult<Object> getSurveyAnswerByUser(HttpServletRequest request, @RequestParam(name = "surveyIds", required = false) List<Integer> surveyIds
            , @RequestParam(name = "questionIds", required = false) List<Integer> questionIds) {
        Integer userId = (Integer) request.getAttribute("userId");
        log.info(">>>>>> 入参[Survey获取答案] : userId = {}, surveyIds = {}, questionIds = {}", userId, surveyIds, questionIds);
        if (userId == null) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }
        return surveyAnswerService.getSurveyAnswer(userId, surveyIds, questionIds);
    }

    @Override
    @DeleteMapping("/survey/answers")
    public ResponseResult<Object> deleteSurveyAnswer(HttpServletRequest request, @RequestParam("surveyIds") List<Integer> surveyIds) {
        Integer userId = (Integer) request.getAttribute("userId");
        log.info(">>>>>> 入参[Survey删除答案] : userId = {}, surveyIds = {}", userId, surveyIds);
        if (userId == null || surveyIds == null) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }
        if (surveyIds.isEmpty()) {
            return new ResponseResult<>(CommonCode.FAIL);
        }
        return surveyAnswerService.deleteSurveyAnswer(userId, surveyIds);
    }
}
