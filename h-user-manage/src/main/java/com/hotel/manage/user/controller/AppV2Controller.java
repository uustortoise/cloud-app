package com.hotel.manage.user.controller;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.hotel.api.user.AppV2ControllerApi;
import com.hotel.common.utils.JsonUtils;
import com.hotel.common.utils.TimeUtils;
import com.hotel.manage.user.service.*;
import com.hotel.model.EventTypeResolver;
import com.hotel.model.nxt.GroupDataSearch;
import com.hotel.model.response.code.CommonCode;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.*;
import com.hotel.model.user.analysis.RoomType;
import com.hotel.model.user.analysis.SpecialEventType;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.Min;
import java.util.*;

@Slf4j
@RestController
@RequestMapping("/app/v2")
public class AppV2Controller implements AppV2ControllerApi {

    @Autowired
    private GroupEventDataService groupEventDataService;
    @Autowired
    private GroupDayIndexService groupDayIndexService;
    @Autowired
    private GroupDayEnvironmentService groupDayEnvironmentService;
    @Autowired
    private GroupDayReportService groupDayReportService;
    @Autowired
    private GroupReportContentService groupReportContentService;
    @Autowired
    private KnowledgeService knowledgeService;
    @Autowired
    private DayIcopeService dayIcopeService;
    @Autowired
    private NotificationLogService notificationLogService;

    @Override
    @GetMapping("/home")
    public ResponseResult<Object> getHomeData(@RequestAttribute("userId") Integer userId, @RequestAttribute(value = "deviceGroupId", required = false) Integer deviceGroupId) {
        log.info(">>>>>> 入参[获取用户首页数据] :  userId = {}", userId);
        if (userId == null) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }
        JSONObject result = new JSONObject();
        if (deviceGroupId != null && deviceGroupId > 0) {
            Calendar calendar = Calendar.getInstance();
            int hour = calendar.get(Calendar.HOUR_OF_DAY);
            if (hour < 12) {
                calendar.add(Calendar.DAY_OF_MONTH, -2);
            } else {
                calendar.add(Calendar.DAY_OF_MONTH, -1);
            }
            TimeUtils.clearTime(calendar);
            GroupReportContent groupReportContent = groupReportContentService.getReport(deviceGroupId, (byte) 1, calendar.getTime());
            if (groupReportContent != null) {
                result.put("introduction", groupReportContent.getSummary());
            }
            List<GroupDayIndex> groupDayIndex = groupDayIndexService.getGroupDayIndex(deviceGroupId, calendar.getTime(), null);
            if (groupDayIndex != null && !groupDayIndex.isEmpty()) {
                result.put("dayIndex", groupDayIndex.get(0));
            }
            DayIcope dayIcope = dayIcopeService.getDayRangeAvgIcope(deviceGroupId, calendar.getTime(), -30);
            if (dayIcope != null) {
                result.put("dayIcope", dayIcope.toDayIcopeScoreJSONObject(calendar.getTime()));
            }
            calendar.add(Calendar.DAY_OF_MONTH, -1);
            DayIcope preDayIcope = dayIcopeService.getDayRangeAvgIcope(deviceGroupId, calendar.getTime(), -30);
            if (preDayIcope != null) {
                result.put("preDayIcope", preDayIcope.toDayIcopeScoreJSONObject(calendar.getTime()));
            }
        }
        result.put("perRate", 99);
        return new ResponseResult<>(CommonCode.SUCCESS, result);
    }

    @Override
    @GetMapping("/environment/{date}")
    public ResponseResult<Object> getEnvironmentData(@RequestAttribute("userId") Integer userId
            , @RequestAttribute(value = "deviceGroupId", required = false) Integer deviceGroupId
            , @PathVariable("date") @DateTimeFormat(pattern = "yyyy-MM-dd") Date date
            , @RequestParam(value = "minutes", required = false, defaultValue = "15") Integer minutes) {
        log.info(">>>>>> 入参[获取报告数据] :  userId = {} , deviceGroupId = {} , date = {}", userId, deviceGroupId, date);
        if (userId == null) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }
        Calendar calendar = Calendar.getInstance();
        TimeUtils.clearTime(calendar);
        boolean isToday = TimeUtils.isDateEqual(date, calendar.getTime());
        Date reportDate = date;
        if (isToday) {
            calendar.setTime(date);
            if (calendar.get(Calendar.HOUR_OF_DAY) < 12) {
                calendar.add(Calendar.DAY_OF_MONTH, -2);
            } else {
                calendar.add(Calendar.DAY_OF_MONTH, -1);
            }
            date = calendar.getTime();
        }
        JSONObject result = new JSONObject();
        if (deviceGroupId != null) {
            GroupDayReport groupDayReport = null;
            if (isToday) {
//                int maxMinutes = calendar.get(Calendar.MINUTE) + calendar.get(Calendar.HOUR_OF_DAY) * 60;
//                List<GroupEventData> groupEventDataList = groupEventDataService.getLastTimeData(deviceGroupId
//                        , Math.min(maxMinutes, minutes));
                List<GroupEventData> groupEventDataList = groupEventDataService.getDayData(deviceGroupId, reportDate);
                if (groupEventDataList != null && !groupEventDataList.isEmpty()) {
                    groupDayReport = new GroupDayReport();
                    groupDayReport.setBedCount(0);
                    groupDayReport.setKitchenCount(0);
                    groupDayReport.setToiletCount(0);
                    groupDayReport.setLivingCount(0);
                    groupDayReport.setOutTime(0);
                    for (GroupEventData groupEventData : groupEventDataList) {
                        RoomType roomType = EventTypeResolver.resolveLocation(groupEventData.getEventType());
                        if (roomType != null) {
                            if (groupDayReport.getLastLocation() == null && roomType != RoomType.NONE) {
                                groupDayReport.setLastLocation(roomType.getCode());
                            }
                            switch (roomType) {
                                case BEDROOM:
                                    groupDayReport.setBedCount(groupDayReport.getBedCount() + 1);
                                    break;
                                case KITCHEN:
                                    groupDayReport.setKitchenCount(groupDayReport.getKitchenCount() + 1);
                                    break;
                                case BATHROOM:
                                    groupDayReport.setToiletCount(groupDayReport.getToiletCount() + 1);
                                    break;
                                case LIVING_ROOM:
                                    groupDayReport.setLivingCount(groupDayReport.getLivingCount() + 1);
                                    break;
                                default:
                                    break;
                            }
                        } else if (groupEventData.getEventType() == SpecialEventType.GO_OUT.getCode()) {
                            groupDayReport.setOutTime(groupDayReport.getOutTime() + 1);
                        }
                    }
                }
            } else {
                groupDayReport = groupDayReportService.getGroupDayReport(deviceGroupId, date);
            }
            if (groupDayReport != null) {
                if (groupDayReport.getBedCount() != null) {
                    result.put("bedroom", groupDayReport.getBedCount());
                }
                if (groupDayReport.getKitchenCount() != null) {
                    result.put("kitchen", groupDayReport.getKitchenCount());
                }
                if (groupDayReport.getToiletCount() != null) {
                    result.put("bathroom", groupDayReport.getToiletCount());
                }
                if (groupDayReport.getLivingCount() != null) {
                    result.put("livingRoom", groupDayReport.getLivingCount());
                }
                if (groupDayReport.getOutTime() != null) {
                    result.put("out", groupDayReport.getOutTime());
                }
                if (groupDayReport.getLastLocation() != null) {
                    result.put("last", groupDayReport.getLastLocation());
                }
            }
        }

        GroupDayEnvironment environment = groupDayEnvironmentService.getGroupDayEnvironment(deviceGroupId, date);
        if (environment != null) {
            if (environment.getT101() != null) {
                result.put("t101", environment.getT101() > 0.39);
            }
            if (environment.getT201() != null) {
                result.put("t201", environment.getT201() > 0.39);
            }
            if (environment.getT904() != null) {
                result.put("t904", environment.getT904() > 0.39);
            }
            if (environment.getT501() != null) {
                result.put("t501", environment.getT501() > 0.39);
            }
            if (environment.getT701() != null) {
                result.put("t701", environment.getT701() > 0.39);
            }
        }
//        result.put("last", LocationType.BATHROOM);
//        result.put("livingRoom", 100);
//        result.put("bedroom", 200);
//        result.put("kitchen", 300);
//        result.put("bathroom", 400);
//        result.put("out", 100);
        return new ResponseResult<>(CommonCode.SUCCESS, result);
    }

    @Override
    @GetMapping("/report/content/{date}/{type}")
    public ResponseResult<Object> getReportContent(@RequestAttribute("userId") Integer userId
            , @RequestAttribute(value = "deviceGroupId", required = false) Integer deviceGroupId
            , @PathVariable("date") @DateTimeFormat(pattern = "yyyy-MM-dd") Date date
            , @PathVariable("type") Integer type) {
        if (userId == null) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }
        GroupReportContent groupReportContent = null;
        if (deviceGroupId != null) {
            groupReportContent = groupReportContentService.getReport(deviceGroupId, type.byteValue(), date);
        }
        JSONObject jsonObject = new JSONObject();
        if (groupReportContent != null) {
            jsonObject.put("report", groupReportContent);
        }
        jsonObject.put("recommendVideo", "https://dl.willh.cn/survey/recommend1.mp4");
        return new ResponseResult<>(CommonCode.SUCCESS, jsonObject);
    }

    @Override
    @GetMapping("/icope")
    public ResponseResult<Object> getICOPEData(@RequestAttribute("userId") Integer userId
            , @RequestAttribute(value = "deviceGroupId", required = false) Integer deviceGroupId) {
        log.info(">>>>>> 入参[获取用户ICOPE数据] :  userId = {}", userId);
        if (userId == null) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_MONTH, -1);
        JSONObject result = new JSONObject();
        if (deviceGroupId != null) {
            DayIcope dayIcope = dayIcopeService.getDayRangeAvgIcope(deviceGroupId, calendar.getTime(), -30);
            if (dayIcope != null) {
                result.put("dayIcope", dayIcope.toDayIcopeScoreJSONObject(calendar.getTime()));
            }
            calendar.add(Calendar.DAY_OF_MONTH, -1);
            DayIcope preDayIcope = dayIcopeService.getDayRangeAvgIcope(deviceGroupId, calendar.getTime(), -30);
            if (preDayIcope != null) {
                result.put("preDayIcope", preDayIcope.toDayIcopeScoreJSONObject(calendar.getTime()));
            }
        }
        JSONObject report = new JSONObject();
        report.put("total", "");
        report.put("vision", "是包括视力清晰度、视野范围及辨色能力。<br>" +
                "影响: 视力下降不仅影响日常生活，还可能增加事故的风险。");
        report.put("mna", "良好的营养对健康至关重要。<br>" +
                "影响: 营养不良会导致免疫力下降（易感染）、肌肉流失（肌少症）、伤口愈合延迟。");
        report.put("sppb", "是指日常活动的能力。<br>" +
                "影响: 活动减少可能引发肌肉萎缩、骨质疏松，形成恶性循环。");
        report.put("ad8", "是指大脑处理资讯的能力，包括记忆力、注意力、判断力、语言能力等。<br>" +
                "影响: 认知功能的下降可能导致日常生活自理困难（如忘记服药、迷路）。长期衰退可能加速身体功能退化。");
        report.put("gds15", "持续的悲伤情绪、失去兴趣或活力，可能伴随身体症状（如失眠、食欲改变）。<br>" +
                "影响: 与其他健康问题互为因果（如行动不便→抑郁→更不愿活动）。");
        report.put("hearing", "是指对声音的感知和理解能力。<br>" +
                "影响: 未矫正的听力损失可能加速认知衰退。");
        result.put("report", report);
        return new ResponseResult<>(CommonCode.SUCCESS, result);
    }

    @Override
    @GetMapping("/adl")
    public ResponseResult<Object> getADLData(@RequestAttribute("userId") Integer userId
            , @RequestAttribute(value = "deviceGroupId", required = false) Integer deviceGroupId
            , @RequestParam(value = "size", required = false, defaultValue = "15") @Min(value = 1) int size) {
        log.info(">>>>>> 入参[获取用户ADL数据] :  userId = {}", userId);
        if (userId == null) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }
        JSONObject result = new JSONObject();
        List<GroupDayIndex> indexList = new ArrayList<>();
        Calendar calendar = Calendar.getInstance();
        TimeUtils.clearTime(calendar);
        Date endTime = calendar.getTime();
        calendar.add(Calendar.DAY_OF_MONTH, -size);
        Date startTime = calendar.getTime();

        if (deviceGroupId != null && deviceGroupId > 0) {
            List<GroupDayIndex> groupDayIndex = groupDayIndexService.getGroupDayIndex(deviceGroupId, startTime, endTime);
            HashMap<Date, GroupDayIndex> map = new HashMap<>();
            if (groupDayIndex != null && !groupDayIndex.isEmpty()) {
                for (GroupDayIndex index : groupDayIndex) {
                    map.put(index.getDate(), index);
                }
            }
            calendar.setTime(startTime);
            for (int i = 0; i < size; i++) {
                GroupDayIndex index = map.getOrDefault(startTime, new GroupDayIndex());
                index.setDate(startTime);
                indexList.add(index);
                calendar.add(Calendar.DAY_OF_MONTH, 1);
                startTime = calendar.getTime();
            }
        } else {
            calendar.setTime(startTime);
            for (int i = 0; i < size; i++) {
                GroupDayIndex index = new GroupDayIndex();
                index.setDate(startTime);
                indexList.add(index);
                calendar.add(Calendar.DAY_OF_MONTH, 1);
                startTime = calendar.getTime();
            }
        }
        result.put("indexList", JsonUtils.toJSONArray(indexList));
        JSONObject tips = new JSONObject();
        tips.put("sleep", "暂无");
        tips.put("motion", "暂无");
        tips.put("toilet", "暂无");
        tips.put("environment", "暂无");
        result.put("tips", tips);
        return new ResponseResult<>(CommonCode.SUCCESS, result);
    }

    @Override
    @GetMapping("/knowledge")
    public ResponseResult<Object> getKnowledge(@RequestAttribute("userId") Integer userId) {
        log.info(">>>>>> 入参[获取Knowledge数据] :  userId = {}", userId);
        if (userId == null) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }
        return new ResponseResult<>(CommonCode.SUCCESS, knowledgeService.getKnowledgeList());
    }

    @Override
    @GetMapping("/knowledge/{id}")
    public ResponseResult<Object> getKnowledgeInfo(@RequestAttribute("userId") Integer userId, @PathVariable("id") Integer id) {
        log.info(">>>>>> 入参[获取KnowledgeInfo数据] :  userId = {}", userId);
        if (userId == null) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }
        return new ResponseResult<>(CommonCode.SUCCESS, knowledgeService.getById(id));
    }

    @Override
    @GetMapping("/notify")
    public ResponseResult<Object> getNotifyList(Integer userId, Integer deviceGroupId, Integer pageNum, Integer size, GroupDataSearch data) {
        log.info(">>>>>> 入参[获取NotifyList数据] :  userId = {}", userId);
        if (userId == null || deviceGroupId == null) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }
        if (data == null) {
            data = new GroupDataSearch();
        }
        data.setUserId(userId);
        data.setGroupId(deviceGroupId);
        return new ResponseResult<>(CommonCode.SUCCESS
                , notificationLogService.queryList(pageNum, size, data, 1).getDataList());
    }

}
