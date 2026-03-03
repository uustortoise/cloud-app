package com.hotel.manage.user.controller;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.hotel.api.user.AppFamilyControllerApi;
import com.hotel.api.user.AppV2ControllerApi;
import com.hotel.common.utils.JsonUtils;
import com.hotel.common.utils.StringUtils;
import com.hotel.common.utils.TimeUtils;
import com.hotel.manage.user.service.*;
import com.hotel.model.EventTypeResolver;
import com.hotel.model.dto.IcopeRangeStat;
import com.hotel.model.nxt.GroupDataSearch;
import com.hotel.model.response.code.CommonCode;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.*;
import com.hotel.model.user.analysis.RoomType;
import com.hotel.model.user.analysis.SpecialEventType;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.util.TextUtils;
import org.jetbrains.annotations.Range;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import java.util.*;

@Slf4j
@RestController
@RequestMapping("/app/f/")
public class AppFamilyController implements AppFamilyControllerApi {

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
    @Autowired
    private IcopeRangeCacheService icopeRangeCacheService;
    @Autowired
    private GroupVitalService groupVitalService;

    @Override
    @GetMapping("/home")
    public ResponseResult<Object> getHomeData(@RequestAttribute("userId") Integer userId, @RequestAttribute("channel") String channel, @RequestAttribute(value = "deviceGroupId", required = false) Integer deviceGroupId) {
        log.info(">>>>>> 入参[子女端获取用户首页数据] :  userId = {}", userId);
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
                GroupDayIndex current = groupDayIndex.get(0);
                result.put("dayIndex", current);

                int totalScore = (int) (((current.getISleep() == null ? 0 : current.getISleep())
                        + (current.getIToilet() == null ? 0 : current.getIToilet())
                        + (current.getIMotion() == null ? 0 : current.getIMotion())) / 3.0f);
                if (totalScore != 0)
                    result.put("totalScore", totalScore);
            }
//            try {
//                GroupVital groupVital = groupVitalService.getLastByDeviceGroupIdAndChannel(deviceGroupId, Integer.parseInt(channel));
//                if (groupVital != null) {
//                    result.put("groupVital", groupVital);
//                }
//            } catch (Exception e) {
//                log.error("获取生命体征数据失败", e);
//            }
        }
        result.put("totalInfo", "我們通過用戶睡眠質素、家中活動量、外出時間、衛生情況、煮食情況等等為用戶的生活習慣進行綜合評分");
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
        String tips = "家人在過去30分鐘在家中活動, 其間並沒有進入洗間及廚房";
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
                int max = 0;
                String location = "家中";
                int outCount = groupDayReport.getOutTime() != null ? groupDayReport.getOutTime() : 0;
                if (outCount > max) {
                    max = outCount;
                    location = "外出";
                }
                int livingCount = groupDayReport.getLivingCount() != null ? groupDayReport.getLivingCount() : 0;
                if (livingCount > max) {
                    max = livingCount;
                    location = "家中客廳";
                }
                int bedroom = groupDayReport.getBedCount() != null ? groupDayReport.getBedCount() : 0;
                if (bedroom > max) {
                    max = bedroom;
                    location = "家中睡房";
                }
                boolean hasBathroom = groupDayReport.getToiletCount() != null && groupDayReport.getToiletCount() > 0;
                boolean hasKitchen = groupDayReport.getKitchenCount() != null && groupDayReport.getKitchenCount() > 0;
                String enterDesc;
                if (!hasBathroom && !hasKitchen) {
                    enterDesc = "並沒有";
                } else {
                    enterDesc = "有";
                }
                tips = String.format(
                        "家人在過去 30分鐘在 %s 活動, 其間%s進入洗間及廚房",
                        location,
                        enterDesc
                );
            }
        }

        result.put("lastInfo", tips);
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
    @GetMapping("/icope/{date}/{count}")
    public ResponseResult<Object> getICOPEData(@RequestAttribute("userId") Integer userId
            , @RequestAttribute(value = "deviceGroupId") Integer deviceGroupId
            , @PathVariable(value = "date") @DateTimeFormat(pattern = "yyyy-MM-dd") Date date
            , @PathVariable(value = "count") @Range(to = 1, from = 365) int count) {
        log.info(">>>>>> 入参[子女端获取用户ICOPE数据] :  userId = {}", userId);
        if (userId == null || deviceGroupId == null) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        count -= 1;  //包括当前日期，所以要减1
        if (count < 0) {
            count = 0;
        }
        JSONObject result = new JSONObject();
        if (deviceGroupId != null) {
            DayIcope dayIcope = dayIcopeService.getDayRangeAvgIcope(deviceGroupId, calendar.getTime(), -count);
            if (dayIcope != null) {
                result.put("dayIcope", dayIcope.toDayIcopeScoreJSONObject2(calendar.getTime()));
                IcopeRangeStat rangeStat = icopeRangeCacheService.getRangeStat(count);
                if (rangeStat != null) {
                    result.put("rank", rangeStat.toDayIcopeRankJSONObject(dayIcope));
                }
            }
        }
        result.put("tips", "我們透過用戶過去 30天的活動狀況、家居環境及用戶填寫的問卷進行用戶「健康功能合評估」(即ICOPE – Integrated Care for Older People)。各項分數呈現與我們的大數據進行比對, 例如用戶在「行動能力」這一領域得到 80分, 代表該用戶在「行動能力」優於約 80% 的同年齡用戶, 屬於在同齡層中表現最佳的 20% 的群體。我們通過大數據比對讓用戶或用戶親屬了解自己在各方面的健康表現。");
        return new ResponseResult<>(CommonCode.SUCCESS, result);
    }

    @Override
    @GetMapping("/icope/{startDate}/{endDate}/{step}")
    public ResponseResult<Object> getICOPEDataGroup(@RequestAttribute("userId") Integer userId
            , @RequestAttribute(value = "deviceGroupId") Integer deviceGroupId
            , @PathVariable(value = "startDate") @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate
            , @PathVariable(value = "endDate") @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate
            , @PathVariable(value = "step") @Range(to = 30, from = 365) int step) {
        log.info(">>>>>> 入参[子女端获取用户ICOPE分组数据] :  userId = {}", userId);
        if (userId == null || deviceGroupId == null) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }
        JSONArray result = new JSONArray();
        List<DayIcope> dayIcopeList = dayIcopeService.listStepAvg(deviceGroupId, startDate, endDate, step);
        for (DayIcope dayIcope : dayIcopeList) {
            result.add(dayIcope.toDayIcopeScoreJSONObject2(startDate));
        }
        return new ResponseResult<>(CommonCode.SUCCESS, result);
    }

    @Override
    @GetMapping("/adl/{date}/{count}")
    public ResponseResult<Object> getADLData(@RequestAttribute("userId") Integer userId
            , @RequestAttribute(value = "deviceGroupId") Integer deviceGroupId
            , @PathVariable(value = "date") @DateTimeFormat(pattern = "yyyy-MM-dd") Date date
            , @PathVariable(value = "count") @Range(to = 1, from = 365) int count) {
        log.info(">>>>>> 入参[子女端获取用户ADL数据] :  userId = {}", userId);
        if (userId == null) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }
        JSONObject result = new JSONObject();
        GroupDayIndex groupDayIndex = null;
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        count -= 1;  //包括当前日期，所以要减1
        Date endTime = calendar.getTime();
        if (count > 0) {
            calendar.add(Calendar.DAY_OF_MONTH, -count);
        }
        Date startTime = calendar.getTime();
        if (deviceGroupId != null && deviceGroupId > 0) {
            if (count == 0) {
                groupDayIndex = groupDayIndexService.getLastBefore(deviceGroupId, startTime);
            } else {
                groupDayIndex = groupDayIndexService.getAvgIndex(deviceGroupId, startTime, endTime);
            }
        }
        if (groupDayIndex != null) {
            result.put("index", groupDayIndex);
            int totalScore = (int) (((groupDayIndex.getISleep() == null ? 0 : groupDayIndex.getISleep())
                    + (groupDayIndex.getIToilet() == null ? 0 : groupDayIndex.getIToilet())
                    + (groupDayIndex.getIMotion() == null ? 0 : groupDayIndex.getIMotion())) / 3.0f);
            if (totalScore != 0)
                result.put("totalScore", totalScore);
        }
        JSONObject tips = new JSONObject();
        tips.put("sleep", "我們通過睡眠時間、轉身次數及起床次數等綜合判斷用戶的睡眠質素");
        tips.put("motion", "我們通過用戶家中活動量、家居範圍及外出時間等等綜合判斷用戶的活動量");
        tips.put("toilet", "我們通過用戶洗手間使用次數、洗澡次數等綜合判斷用戶的個人衛生情況");
        tips.put("environment", "我們以家居通風、溫度、濕度等等綜合判斷用戶家居環境情況");
        tips.put("total", "我們通過用戶睡眠質素、家中活動量、外出時間、衛生情況、煮食情況等等為用戶的生活習慣進行綜合評分");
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
    @GetMapping("/notify/{level}")
    public ResponseResult<Object> getNotifyList(Integer userId, Integer deviceGroupId, Integer pageNum, Integer size
            , @PathVariable("level") Integer level) {
        log.info(">>>>>> 入参[获取NotifyList数据] :  userId = {}", userId);
        if (userId == null || deviceGroupId == null || level == null) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }
        GroupDataSearch data = new GroupDataSearch();
        data.setUserId(userId);
        data.setGroupId(deviceGroupId);
        if (level > 0) {
            data.setLevel(level);
        }
        return new ResponseResult<>(CommonCode.SUCCESS
                , notificationLogService.queryList(pageNum, size, data, 1).getDataList());
    }

    @RequestMapping(
            value = "/vital",
            method = {RequestMethod.POST, RequestMethod.PUT}
    )
    public ResponseResult<Object> updateGroupVital(HttpServletRequest request, @RequestAttribute("userId") Integer userId, @RequestAttribute("channel") String channel, @RequestAttribute("deviceGroupId") Integer deviceGroupId, @RequestBody GroupVital vital) {
        log.info(">>>>>> 入参[更新生命体征数据] :  userId = {}", userId);
        if (deviceGroupId == null || StringUtils.isBlank(channel) || vital == null) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }
        GroupVital old = groupVitalService.getLastByDeviceGroupIdAndChannel(deviceGroupId, Integer.valueOf(channel));
        if (old != null) {
            vital.setId(old.getId());
        }
        vital.setChannel(Integer.parseInt(channel));
        vital.setGroupId((long) deviceGroupId);
        groupVitalService.saveOrUpdate(vital);
        return new ResponseResult<>(CommonCode.SUCCESS, vital);
    }

    @Override
    @GetMapping("/vital")
    public ResponseResult<Object> getGroupVital(@RequestAttribute("userId") Integer userId, @RequestAttribute("channel") String channel, @RequestAttribute("deviceGroupId") Integer deviceGroupId) {
        log.info(">>>>>> 入参[获取生命体征数据] :  userId = {}", userId);
        if (deviceGroupId == null || StringUtils.isBlank(channel)) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }
        return new ResponseResult<>(CommonCode.SUCCESS, groupVitalService.getLastByDeviceGroupIdAndChannel(deviceGroupId, Integer.valueOf(channel)));
    }

}
