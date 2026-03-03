package com.hotel.manage.user.controller;

import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hotel.api.user.GroupAnalysisDataControllerApi;
import com.hotel.common.constants.MQConstants;
import com.hotel.common.exception.CustomException;
import com.hotel.common.utils.TimeUtils;
import com.hotel.manage.user.service.*;
import com.hotel.model.nxt.GroupDataSearch;
import com.hotel.model.response.code.CommonCode;
import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

@Slf4j
@RestController
public class GroupAnalysisDataController implements GroupAnalysisDataControllerApi {

    @Autowired
    private GroupEventDataService groupAnalysisDataService;
    @Autowired
    private GroupEventService groupEventService;
    @Autowired
    private GroupDayReportService groupDayReportService;
    @Autowired
    private GroupWeeklyReportService groupWeeklyReportService;
    @Autowired
    private GroupMonthlyReportService groupMonthlyReportService;
    @Autowired
    private GroupReportContentService groupReportContentService;
    @Autowired
    private UserDeviceGroupService userDeviceGroupService;
    @Autowired
    private SurveyAnswerService surveyAnswerService;
    @Autowired
    private AmqpTemplate amqpTemplate;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private DeviceGroupService deviceGroupService;
    @Autowired
    private GroupEventStatusService groupEventStatusService;

    @Override
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('nxtdata:list')")
    @GetMapping("/analysis/list")
    public ResponseResult<QueryResult<GroupEventData>> listGroupEventData(Integer pageNum, Integer size, GroupDataSearch data) {
        log.info(">>>>>> 入参[查询GroupAnalysisData列表] : pageNum = {}, size = {},  GroupAnalysisDataSearch = {}", pageNum, size, JSON.toJSONString(data));
        return groupAnalysisDataService.queryList(pageNum, size, data);
    }

    @Override
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('nxtdata:list')")
    @GetMapping("/analysis/event/list")
    public ResponseResult<QueryResult<GroupEvent>> listGroupEvent(Integer pageNum, Integer size, GroupDataSearch data) {
        log.info(">>>>>> 入参[查询GroupEventData列表] : pageNum = {}, size = {},  GroupAnalysisDataSearch = {}", pageNum, size, JSON.toJSONString(data));
        return groupEventService.queryList(pageNum, size, data);
    }

    @Override
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('nxtdata:list')")
    @GetMapping("/analysis/event/status/list")
    public ResponseResult<QueryResult<GroupEventStatus>> listGroupEventStatus(Integer pageNum, Integer size, GroupDataSearch data) {
        log.info(">>>>>> 入参[查询GroupEventStatus列表] : pageNum = {}, size = {},  GroupAnalysisDataSearch = {}", pageNum, size, JSON.toJSONString(data));
        return groupEventStatusService.queryList(pageNum, size, data);
    }

    @Override
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('nxtdata:list')")
    @GetMapping("/analysis/report/list")
    public ResponseResult<QueryResult<GroupDayReport>> listGroupDayReport(Integer pageNum, Integer size, GroupDataSearch data) {
        log.info(">>>>>> 入参[查询GroupDayReport列表] : pageNum = {}, size = {},  GroupDayReportSearch = {}", pageNum, size, JSON.toJSONString(data));
        return groupDayReportService.queryList(pageNum, size, data);
    }

    @Override
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('nxtdata:list')")
    @GetMapping("/analysis/report/weekly/list")
    public ResponseResult<QueryResult<GroupWeeklyReport>> listGroupWeeklyReport(Integer pageNum, Integer size, GroupDataSearch data) {
        log.info(">>>>>> 入参[查询GroupWeeklyReport列表] : pageNum = {}, size = {},  GroupDayReportSearch = {}", pageNum, size, JSON.toJSONString(data));
        return groupWeeklyReportService.queryList(pageNum, size, data);
    }

    @Override
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('nxtdata:list')")
    @GetMapping("/analysis/report/monthly/list")
    public ResponseResult<QueryResult<GroupMonthlyReport>> listGroupMonthlyReport(Integer pageNum, Integer size, GroupDataSearch data) {
        log.info(">>>>>> 入参[查询GroupMonthlyReport列表] : pageNum = {}, size = {},  GroupDayReportSearch = {}", pageNum, size, JSON.toJSONString(data));
        return groupMonthlyReportService.queryList(pageNum, size, data);
    }

    @Override
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('nxtdata:list')")
    @GetMapping("/analysis/report/content/list")
    public ResponseResult<QueryResult<GroupReportContent>> listGroupDayReportContent(Integer pageNum, Integer size, GroupDataSearch data) {
        log.info(">>>>>> 入参[查询GroupReportContent列表] : pageNum = {}, size = {},  GroupReportContent = {}", pageNum, size, JSON.toJSONString(data));
        return groupReportContentService.queryList(pageNum, size, data);
    }

    @Override
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('nxtdata:list')")
    @PutMapping("/analysis/report/content/reset/{startTime}")
    public ResponseResult<Object> resetGroupDayReport(@PathVariable @DateTimeFormat(pattern = "yyyy-MM-dd") Date startTime,
                                                      @RequestParam(required = false) Integer groupId,
                                                      @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date endTime) {
        log.info(">>>>>> 入参[重新计算报告content列表] : groupId = {}, startTime = {}, endTime = {}", groupId, startTime, endTime);
        if (startTime == null) {
            throw new CustomException(CommonCode.INVALID_PARAM);
        }
        List<GroupDayReport> list = groupDayReportService.querySearch(new GroupDataSearch(null, groupId, startTime, endTime), -1);
        if (list != null && !list.isEmpty()) {
            UserDeviceGroup userDeviceGroup = userDeviceGroupService.selectByGroupId(groupId);
            int userAge = 0;
            int gender = 0;
            ArrayList<Integer> userDisease = new ArrayList<>();
            if (userDeviceGroup != null && userDeviceGroup.getUserId() != null) {
                List<SurveyAnswer> surveyAnswers = surveyAnswerService.selectLatestByUserAndQuestions(userDeviceGroup.getUserId(), Arrays.asList(3, 4, 17));
                if (surveyAnswers != null && !surveyAnswers.isEmpty()) {
                    for (SurveyAnswer surveyAnswer : surveyAnswers) {
                        if (surveyAnswer.getQuestionId() == 4) {
                            Integer age = TimeUtils.calculateAge(surveyAnswer.getValue());
                            if (age != null) {
                                userAge = age;
                            }
                        } else if (surveyAnswer.getQuestionId() == 17 && surveyAnswer.getKey() != null) {
                            userDisease.add(surveyAnswer.getKey());
                        } else if (surveyAnswer.getQuestionId() == 3 && surveyAnswer.getKey() != null) {
                            gender = surveyAnswer.getKey();
                        }
                    }
                }
            }
            int finalUserAge = userAge;
            for (GroupDayReport groupDayReport : list) {
                try {
                    String json = objectMapper.writeValueAsString(groupDayReport);
                    amqpTemplate.convertAndSend(MQConstants.Queue.Q_REPORT_MESSAGE
                            , json,
                            message -> {
                                // 添加自定义 Header
                                message.getMessageProperties().setHeader("type", 1);  //1日报
                                message.getMessageProperties().setHeader("type", 1);  //1日报
                                message.getMessageProperties().setHeader("age", finalUserAge);
                                message.getMessageProperties().setHeader("disease", userDisease);
                                return message;
                            });
                } catch (Exception e) {
                    log.error("重新计算日报失败", e);
                }
            }
        }
        return new ResponseResult<>(CommonCode.SUCCESS);
    }

    @Override
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('nxtdata:list')")
    @RequestMapping(value = "/analysis/report/content", method = {RequestMethod.POST, RequestMethod.PUT})
    public ResponseResult<Object> updateGroupReportContent(HttpServletRequest request, GroupReportContent groupReportContent) {
        String method = request.getMethod();
        log.info(">>>>>> 入参[更新报告content列表] : groupId = {}, reportDate = {}", groupReportContent.getGroupId(), groupReportContent.getReportDate());
        if (groupReportContent.getGroupId() == null || groupReportContent.getReportDate() == null || groupReportContent.getReportType() == null)
            return new ResponseResult<>(CommonCode.INVALID_PARAM);

        if ("PUT".equalsIgnoreCase(method) &&
                (groupReportContent.getId() == null || deviceGroupService.getById(groupReportContent.getGroupId()) == null)) {
            return new ResponseResult<>(CommonCode.FAIL);
        }
        if (groupReportContent.getId() == null) {
            GroupReportContent old = groupReportContentService.getReport(groupReportContent);
            if (old != null) {
                groupReportContent.setId(old.getId());
                if (groupReportContent.getSummary() == null) {
                    groupReportContent.setSummary(old.getSummary());
                }
            }
        }
        if (groupReportContent.getSummary() == null) {
            groupReportContent.setSummary("");
        }
        if (groupReportContentService.saveOrUpdate(groupReportContent)) {
            return new ResponseResult<>(CommonCode.SUCCESS);
        }
        return new ResponseResult<>(CommonCode.FAIL);
    }

}
