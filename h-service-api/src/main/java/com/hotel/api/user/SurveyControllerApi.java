package com.hotel.api.user;

import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.Survey;
import com.hotel.model.user.SurveyAnswer;
import com.hotel.model.user.SurveyQuestion;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.Min;
import java.util.List;

@Api(tags = "问卷相关接口")
public interface SurveyControllerApi {

    @ApiOperation("查询问卷列表")
    ResponseResult<QueryResult<Survey>> listSurvey(@RequestParam("page") @Min(value = 1) Integer pageNum,
                                                   @RequestParam("size") @Min(value = 1) Integer size,
                                                   @RequestHeader(required = false) Survey data);

    @ApiOperation("查询问卷问题列表")
    ResponseResult<QueryResult<SurveyQuestion>> listSurveyQuestion(@RequestParam("page") @Min(value = 1) Integer pageNum,
                                                                   @RequestParam("size") @Min(value = 1) Integer size,
                                                                   @RequestHeader(required = false) SurveyQuestion data);

    @ApiOperation("查询问卷答案列表")
    ResponseResult<QueryResult<SurveyAnswer>> listSurveyAnswer(@RequestParam("page") @Min(value = 1) Integer pageNum,
                                                               @RequestParam("size") @Min(value = 1) Integer size,
                                                               @RequestHeader(required = false) SurveyAnswer data);

    @ApiOperation("添加问卷")
    ResponseResult<Object> addSurvey(HttpServletRequest request, @RequestBody Survey survey);

    @ApiOperation("修改问卷")
    ResponseResult<Object> updateSurvey(HttpServletRequest request, @RequestBody Survey survey);

    @ApiOperation("添加问卷题目")
    ResponseResult<Object> addSurveyQuestion(HttpServletRequest request, @RequestBody SurveyQuestion question);

    @ApiOperation("修改问卷题目")
    ResponseResult<Object> updateSurveyQuestion(HttpServletRequest request, @RequestBody SurveyQuestion question);

    @ApiOperation("删除问卷题目")
    ResponseResult<Object> deleteSurveyQuestion(HttpServletRequest request, @PathVariable("questionId") Integer questionId);

    @ApiOperation("是否填写相关问卷")
    ResponseResult<Object> userHasSurvey(HttpServletRequest request, @PathVariable("surveyId") Integer surveyId);

    @ApiOperation("是否填写相关问卷")
    ResponseResult<Object> getSurveyConfig(HttpServletRequest request, @PathVariable("surveyId") Integer surveyId, @RequestParam(required = false) String lang);

    @ApiOperation("提交问卷答案")
    ResponseResult<Object> addSurveyAnswer(HttpServletRequest request, @RequestBody String answers);

    @ApiOperation("获取问卷答案")
    ResponseResult<Object> getSurveyAnswerByUser(HttpServletRequest request, @RequestParam(name = "surveyIds", required = false) List<Integer> surveyIds
            , @RequestParam(name = "questionIds", required = false) List<Integer> questionIds);

    @ApiOperation("删除问卷答案")
    ResponseResult<Object> deleteSurveyAnswer(HttpServletRequest request, @RequestParam("surveyIds") List<Integer> surveyIds);

}
