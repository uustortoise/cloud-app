package com.hotel.analysis.controller;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hotel.analysis.core.cache.window.StatWindowFactory;
import com.hotel.analysis.core.calculation.BasePersonCalculation;
import com.hotel.analysis.core.calculation.PersonCalculationFactory;
import com.hotel.analysis.core.condition.ConditionSatisfiedCounter;
import com.hotel.analysis.core.data.TimedSensorDataAggregator;
import com.hotel.analysis.core.data.TimedSensorDataAggregatorFactoryImpl;
import com.hotel.analysis.core.model.ReportEventConfig;
import com.hotel.analysis.core.notify.NotificationDayManager;
import com.hotel.analysis.core.rule.ReportEventRule;
import com.hotel.analysis.service.*;
import com.hotel.api.analysis.AnalysisDayControllerApi;
import com.hotel.common.MutablePair;
import com.hotel.common.MutableTriple;
import com.hotel.common.constants.MQConstants;
import com.hotel.common.utils.JsonUtils;
import com.hotel.common.utils.TimeUtils;
import com.hotel.model.EventTypeResolver;
import com.hotel.model.nxt.RawData;
import com.hotel.model.nxt.RawDataType;
import com.hotel.model.user.*;
import com.hotel.model.user.analysis.EventCategory;
import com.hotel.model.user.analysis.RoomType;
import com.hotel.model.user.analysis.SleepEventType;
import com.hotel.model.user.analysis.SpecialEventType;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.util.TextUtils;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.PostConstruct;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;

@RestController
@Slf4j
@EnableScheduling
public class AnalysisDayController implements AnalysisDayControllerApi {

    static final String TASK_LOCK_KEY_DAY_REPORT = "DayReportTask";

    @Autowired
    private TaskScheduler taskScheduler;
    @Autowired(required = false)
    private RedissonClient redisson;

    @Autowired
    private GroupEventService groupEventService;
    @Autowired
    private GroupEventStatusService groupEventStatusService;
    @Autowired
    private GroupEventDataService groupEventDataService;
    @Autowired
    private DeviceGroupService deviceGroupService;
    @Autowired
    private DeviceService deviceService;
    @Autowired
    private GroupDayReportService groupDayReportService;
    @Autowired
    private GroupDayIndexService groupDayIndexService;
    @Autowired
    private GroupDayEnvironmentService groupDayEnvironmentService;
    @Autowired
    private RawDataService rawDataService;
    @Autowired
    private DayIcopeService dayIcopeService;
    @Autowired
    UserInfoService userInfoService;

    @Autowired
    private AmqpTemplate amqpTemplate;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private PersonCalculationFactory personCalculationFactory;
    @Autowired
    UserDeviceGroupService userDeviceGroupService;
    @Autowired
    SurveyAnswerService surveyAnswerService;
    @Autowired
    StatWindowFactory statWindowFactory;

    @Autowired
    NotificationDayManager notificationDayManager;

    @PostConstruct
    public void init() {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        try {
//            Date startTime = formatter.parse("2026-01-12 00:00:00");
//            Date endTime = formatter.parse("2026-01-13 13:00:00");
//            analysisDayReport(startTime, endTime);
            Date startTime = null;
            taskScheduler.schedule(() -> {
                try {
                    analysisDayReport(startTime, null);
                } catch (Exception ignore) {
                }
            }, new Date(System.currentTimeMillis() + 900_000));  //启动15分钟后开始补充日报
        } catch (Exception ignore) {
        }
    }

    @Scheduled(cron = "0 10 12 * * ?")
    public void dealDayReportTask() {
        RLock lock = redisson.getLock(TASK_LOCK_KEY_DAY_REPORT);
        boolean res = false;
        try {
            res = lock.tryLock(2, 20, TimeUnit.MINUTES);  //最多等待2分钟，持有20分钟的锁
            if (res) {
                analysisDayReport(null, null);
            }
        } catch (Exception e) {
            log.error("DayReportTask Error", e);
        } finally {
            if (res)
                lock.unlock();
        }
    }

    /**
     * 计算日报
     *
     * @param startTime
     * @param endTime
     */
    private void analysisDayReport(Date startTime, Date endTime) {

        Calendar tasKEndCalendar = Calendar.getInstance();   //获取当前时间为结束
        TimeUtils.clearTimeSaveHour(tasKEndCalendar);

        if (endTime != null && TimeUtils.isLessThanOrEqual(endTime, tasKEndCalendar.getTime())) {
            tasKEndCalendar.setTime(endTime); //如果结束时间小于当前时间，替换
            TimeUtils.clearTimeSaveHour(tasKEndCalendar);
        }

        //endCalendar一定比now小
        if (tasKEndCalendar.get(Calendar.HOUR_OF_DAY) < 10     //结束时间小于10点,并且是当天
                && TimeUtils.isDateEqual(Calendar.getInstance().getTime(), tasKEndCalendar.getTime())) {
            tasKEndCalendar.add(Calendar.DAY_OF_MONTH, -1);  //设置前一天为结束时间
        }

        Calendar taskStartCalendar = Calendar.getInstance();
        taskStartCalendar.setTime(tasKEndCalendar.getTime());
        TimeUtils.clearTime(taskStartCalendar);
        taskStartCalendar.add(Calendar.DAY_OF_MONTH, -1);   //默认前一天0点开始计算
        taskStartCalendar.set(Calendar.HOUR_OF_DAY, 0);
        //如果设置了开始时间，且开始小于前一天的0点，替换
        if (startTime != null && TimeUtils.isLessThanOrEqual(startTime, taskStartCalendar.getTime())) {
            taskStartCalendar.setTime(startTime);
            TimeUtils.clearTime(taskStartCalendar);
        }

        //不满足时间范围，跳过
        if (tasKEndCalendar.before(taskStartCalendar)) {
            return;
        }

        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        ArrayList<Integer> types = new ArrayList<>();  //需要用到的数据
        types.add(RawDataType.MOTION);
        types.add(RawDataType.TEMPERATURE);
        types.add(RawDataType.HUMIDITY);
        types.add(RawDataType.LIGHT);
        types.add(RawDataType.CO2);
        types.add(RawDataType.SOUND);

        List<DeviceGroup> groups = deviceGroupService.list();

        boolean needNotify = false;

        for (DeviceGroup group : groups) {
            try {
                Calendar currentStartCalendar = Calendar.getInstance();
                currentStartCalendar.setTime(taskStartCalendar.getTime());
                //获取设备组设备
                List<Device> devices = deviceService.selectByDeviceGroupId(group.getId());
                if (devices == null || devices.isEmpty()) {   //没有设备数据跳过
                    continue;
                }
                if (TextUtils.isBlank(group.getConfig())) {
                    continue;   //没有配置文件
                }
                //获取设备配置
                GroupConfig groupConfig;
                try {
                    groupConfig = JsonUtils.toBean(group.getConfig(), GroupConfig.class);
                } catch (Exception e) {
                    log.error("解析配置文件失败{}", group, e);
                    continue;
                }
                ReportEventConfig reportEventConfigs = ReportEventConfig.toReportEventConfig(groupConfig.getDayReport());
                HashMap<String, Integer> devicesIdsMap = new HashMap<>();
                for (GroupConfig.DeviceConfig config : groupConfig.getDevicesInfo()) {
                    if (config.getLocationType() != 0 && StringUtils.isNotBlank(config.getDeviceId())) {
                        devicesIdsMap.put(config.getDeviceId(), config.getLocationType());
                    }
                }
                HashMap<Integer, Device> devicesLocationMap = new HashMap<>();
                for (Device device : devices) {
                    Integer location = devicesIdsMap.get(device.getDeviceId());
                    if (location != null) {
                        devicesLocationMap.put(location, device);
                    }
                }
                HashMap<Integer, Float> sleepConfig = new HashMap<>();
                if (groupConfig.getSleepConfig() != null) {
                    for (GroupConfig.SleepConfig config : groupConfig.getSleepConfig()) {
                        sleepConfig.put(config.getLocationType(), config.getMinActiveValue());
                    }
                }

                Calendar currentEndCalendar = Calendar.getInstance();
                Calendar currentDayEndCalendar = Calendar.getInstance();

                int userAge = 0;
                int roomSize = 80;
                List<UserInfo> userInfos = null;
                ArrayList<Integer> userDisease = new ArrayList<>();
                UserDeviceGroup userDeviceGroup = userDeviceGroupService.selectByGroupId(group.getId());
                if (userDeviceGroup != null && userDeviceGroup.getUserId() != null) {
                    userInfos = userInfoService.getByUserId(userDeviceGroup.getUserId());
                    List<SurveyAnswer> surveyAnswers = surveyAnswerService.selectLatestByUserAndQuestions(userDeviceGroup.getUserId(), Arrays.asList(4, 17));
                    if (surveyAnswers != null && !surveyAnswers.isEmpty()) {
                        for (SurveyAnswer surveyAnswer : surveyAnswers) {
                            if (surveyAnswer.getQuestionId() == 4) {
                                Integer age = TimeUtils.calculateAge(surveyAnswer.getValue());
                                if (age != null) {
                                    userAge = age;
                                }
                            } else if (surveyAnswer.getQuestionId() == 17 && surveyAnswer.getKey() != null) {
                                userDisease.add(surveyAnswer.getKey());
                            } else if (surveyAnswer.getQuestionId() == 72 && surveyAnswer.getValue() != null) {
                                try {
                                    int size = Integer.parseInt(surveyAnswer.getValue());
                                    if (size >= 10 && size <= 80)
                                        roomSize = size;
                                } catch (Exception ignore) {
                                }
                            }
                        }
                    }
                }

                BasePersonCalculation basePersonCalculation = personCalculationFactory.buildCalculation(userAge, roomSize);
                //清理旧数据
                groupDayReportService.removeGroupDayReport(group.getId(), taskStartCalendar.getTime(), tasKEndCalendar.getTime());

                //循环计算指定时间的报告，开始到结束同一天不计算
                while (currentStartCalendar.getTime().before(tasKEndCalendar.getTime())
                        && !TimeUtils.isDateEqual(currentStartCalendar.getTime(), tasKEndCalendar.getTime())) {
                    try {
                        //查询当前时间是否计算过
                        GroupDayReport groupDayReport = groupDayReportService.getGroupDayReport(group.getId(), currentStartCalendar.getTime());
                        if (groupDayReport == null) {
                            groupDayReport = new GroupDayReport();
                            groupDayReport.setGroupId(group.getId());
                            groupDayReport.setDate(currentStartCalendar.getTime());

                            GroupDayIndex groupDayIndex = groupDayIndexService.getGroupDayIndex(group.getId(), currentStartCalendar.getTime());
                            if (groupDayIndex == null) {
                                groupDayIndex = new GroupDayIndex();
                                groupDayIndex.setGroupId(group.getId());
                                groupDayIndex.setDate(currentStartCalendar.getTime());
                            }
                            GroupDayEnvironment groupDayEnvironment = groupDayEnvironmentService.getGroupDayEnvironment(group.getId(), currentStartCalendar.getTime());
                            if (groupDayEnvironment == null) {
                                groupDayEnvironment = new GroupDayEnvironment();
                                groupDayEnvironment.setGroupId(group.getId());
                                groupDayEnvironment.setDate(currentStartCalendar.getTime());
                            }
                            DayIcope dayIcope = dayIcopeService.getDyaIcope(group.getId(), currentStartCalendar.getTime());
                            if (dayIcope == null) {
                                dayIcope = new DayIcope();
                                dayIcope.setGroupId(group.getId());
                                dayIcope.setTime(currentStartCalendar.getTime());
                            }

                            //取第二天前数据位当天结束数据
                            currentDayEndCalendar.setTime(currentStartCalendar.getTime());
                            currentDayEndCalendar.add(Calendar.DAY_OF_MONTH, 1);

                            //多判断12小时用于处理睡眠数据
                            currentEndCalendar.setTime(currentStartCalendar.getTime());
                            currentEndCalendar.add(Calendar.DAY_OF_MONTH, 1);
                            currentEndCalendar.set(Calendar.HOUR_OF_DAY, 12);

                            //获取每分钟的分析数据
                            List<GroupEventData> groupEventDataList = groupEventDataService.getGroupEventData(group.getId()
                                    , currentStartCalendar.getTime(), currentEndCalendar.getTime());
                            if (!groupEventDataList.isEmpty()) {  //有直接跳过
                                //获取这个时间段的特殊事件，按开始时间排序，特殊事件同一个时间只有一个
                                List<GroupEvent> groupEvents = groupEventService.listByGroupId(group.getId(), currentStartCalendar.getTime()
                                        , currentEndCalendar.getTime());  //需要第二天数据
                                //存储睡眠数据
                                List<GroupEvent> sleepEvents = new ArrayList<>();
                                //存储外出数据
                                List<GroupEvent> goOutEvents = new ArrayList<>();
//                                int sleepType = SleepEventType.SLEEP.toEventType(RoomType.BEDROOM);
                                List<GroupEvent> otherEvents = new ArrayList<>();
                                for (GroupEvent groupEvent : groupEvents) {
                                    if (groupEvent.getEventType() == SpecialEventType.GO_OUT.getCode()) {
                                        goOutEvents.add(groupEvent);
                                    } else {
                                        otherEvents.add(groupEvent);
                                    }
                                }
                                groupEventService.removeBatchByIds(otherEvents);
                                otherEvents.clear();
                                ArrayList<GroupEvent> groupAllEvents = analysisGroupEvents(group.getId(), sleepEvents, goOutEvents, formatter, devicesLocationMap, reportEventConfigs, currentStartCalendar, currentEndCalendar, currentEndCalendar);
                                int goOutCountIndex = 0;
                                GroupEvent goOutEvent = null;
                                if (!goOutEvents.isEmpty()) {
                                    goOutEvent = goOutEvents.get(goOutCountIndex);
                                }
                                int showerCount = 0;
                                Integer showerType = EventCategory.SHOWER.toEventType(RoomType.BATHROOM);
                                for (GroupEvent groupEvent : groupAllEvents) {
                                    if (showerType.equals(groupEvent.getEventType()))
                                        showerCount++;
                                }
                                ArrayList<GroupEvent> mainSleepEvents = new ArrayList<>(); //所有主睡眠
                                int mainSleep = 0;
                                int napSleep = 0;
                                int mainSleepTime = 0;
                                int napSleepTime = 0;
                                int mainSleepDangerMorning = 0;
//                                int maxMainSleep = 0;
                                GroupEvent mainSleepEvent = null;  //合并后的主睡眠
                                if (!sleepEvents.isEmpty()) {
                                    for (GroupEvent sleep : sleepEvents) {
                                        int durationTime = sleep.getDurationMinutes();
                                        if (TimeUtils.inMainSleepTime(currentStartCalendar.getTime(), sleep.getStartTime())) {
                                            mainSleepEvents.add(sleep);
                                            mainSleep++;
//                                            mainSleepTime += durationTime;
                                            if (TimeUtils.isAfterNextDayHour(currentStartCalendar.getTime(), sleep.getStartTime(), 9)) {
                                                mainSleepDangerMorning++;
                                            }
//                                            if (durationTime > maxMainSleep) {
//                                                mainSleepEvent = sleep;
//                                                maxMainSleep = durationTime;
//                                            }
                                        } else {
                                            napSleep++;
                                            napSleepTime += durationTime;
                                        }
                                    }
                                }
                                if (!mainSleepEvents.isEmpty()) {
                                    mainSleepEvent = mainSleepEvents.get(0).clone();
                                    mainSleepEvent.setId(null);
                                    mainSleepEvent.setEndTime(mainSleepEvents.get(mainSleepEvents.size() - 1).getEndTime());
                                    mainSleepTime = mainSleepEvent.getDurationMinutes();
                                }
                                //进入分析
                                float homeTime = 0;
                                int bedRoomCount = 0;
                                int livingRoomCount = 0;
                                int toiletCount = 0;
                                int toiletUseCount = 0;
                                int kitchenCount = 0;
                                int kitchen_long_duration_count = 0;
                                int lastLocationDuration = 0;
                                int maxKitchenDuration = 0;
                                int lastLocation = -1;
                                Integer lastEventType = null;
                                HashMap<Integer, Integer> locationCountMap = new HashMap<>();
                                for (GroupEventData groupEventData : groupEventDataList) {
                                    boolean inDay = groupEventData.getTime().getTime() < currentDayEndCalendar.getTime().getTime();
                                    if (groupEventData.getEventType() == null) //无效数据
                                        continue;
                                    if (inDay) {
                                        //判断是否进入下一次外出
                                        if (goOutEvent != null && groupEventData.getTime().getTime() >= goOutEvent.getEndTime().getTime()) {
                                            goOutCountIndex++;
                                            if (goOutCountIndex < goOutEvents.size()) {  //还有外出数据取下一个
                                                goOutEvent = goOutEvents.get(goOutCountIndex);
                                            }
                                        }
                                        if (goOutEvent != null && groupEventData.getTime().getTime() >= goOutEvent.getStartTime().getTime() && groupEventData.getTime().getTime() <= goOutEvent.getEndTime().getTime()) {
                                            Integer goOutMinuteCount = locationCountMap.getOrDefault(SpecialEventType.GO_OUT.getCode(), 0);
                                            goOutMinuteCount++;
                                            locationCountMap.put(SpecialEventType.GO_OUT.getCode(), goOutMinuteCount);
                                            //在外出直接跳过
                                            lastEventType = SpecialEventType.GO_OUT.getCode();
                                            lastLocation = -1;
                                            lastLocationDuration = 0;
                                            continue;
                                        }
                                        //统计在哪个位置
                                        RoomType roomType = EventTypeResolver.resolveLocation(groupEventData.getEventType());
                                        if (roomType == null) {
                                            lastEventType = null;
                                            lastLocation = -1;
                                            lastLocationDuration = 0;
                                            continue;
                                        }
                                        if (roomType == RoomType.NONE && lastEventType != null) {  //如果是None，取上一次填充
                                            roomType = EventTypeResolver.resolveLocation(lastEventType);
                                            if (roomType == null) {   //null 时候是外出
                                                lastEventType = null;
                                                lastLocation = -1;
                                                lastLocationDuration = 0;
                                                continue;
                                            }
                                        }
                                        //在家里
                                        homeTime++;
                                        int count = locationCountMap.computeIfAbsent(roomType.getCode(), k -> 0);
                                        locationCountMap.put(roomType.getCode(), count + 1);

                                        if (roomType.getCode() == lastLocation) {  //与上一次是相同房间
                                            lastLocationDuration++;
                                        } else {
                                            if (lastLocation == RoomType.KITCHEN.getCode()) {
                                                maxKitchenDuration = Math.max(maxKitchenDuration, lastLocationDuration);//最大厨房逗留时长
                                            } else if (lastLocation == RoomType.BATHROOM.getCode() && lastLocationDuration >= 2) {
                                                toiletUseCount++;  //大于两分钟才计算厕所次数
                                            }
                                            lastLocationDuration = 1;
                                        }

                                        switch (roomType) {
                                            case LIVING_ROOM:
                                                livingRoomCount++;
                                                break;
                                            case BEDROOM:
                                                bedRoomCount++;
                                                break;
                                            case KITCHEN:
                                                kitchenCount++;
                                                break;
                                            case BATHROOM:
                                                toiletCount++;
                                                break;
                                        }

                                        lastEventType = groupEventData.getEventType();
                                        lastLocation = roomType.getCode();
                                    }
                                }

                                //获取当天的所有房间的传感器数据
                                HashMap<Integer, MutablePair<Double, Integer>> sleepTimeSumData = new HashMap<>();
                                HashMap<Integer, MutablePair<Double, Integer>> hours701SumData = new HashMap<>();
                                HashMap<Integer, Double> max904Data = new HashMap<>();
                                HashMap<Integer, Integer> typeIndex = new HashMap<>();
                                double total800 = analysisDayRawData(groupDayReport, sleepConfig, devices, types, formatter, currentStartCalendar, currentEndCalendar, currentEndCalendar
                                        , devicesIdsMap, mainSleepEvents, mainSleepEvent, sleepTimeSumData, hours701SumData, max904Data, lastLocation, typeIndex, goOutEvents);

                                //暂时没用到了，可能会删除
                                int sleepAmbientGoodCount = 0;
                                if (!sleepTimeSumData.isEmpty()) {
                                    MutablePair<Double, Integer> vC02 = sleepTimeSumData.getOrDefault(RawDataType.CO2, new MutablePair<>(0d, 0));
                                    if (vC02.second > 0 && vC02.first / vC02.second < 1000) {
                                        sleepAmbientGoodCount++;
                                    }
                                    MutablePair<Double, Integer> vTemperature = sleepTimeSumData.getOrDefault(RawDataType.TEMPERATURE, new MutablePair<>(0d, 0));
                                    if (vTemperature.second > 0) {
                                        double avg = vTemperature.first / vTemperature.second;
                                        if (avg >= 18 && avg <= 22)
                                            sleepAmbientGoodCount++;
                                    }
                                    MutablePair<Double, Integer> v201 = sleepTimeSumData.getOrDefault(RawDataType.HUMIDITY, new MutablePair<>(0d, 0));
                                    if (v201.second > 0) {
                                        double avg = v201.first / v201.second;
                                        if (avg >= 40 && avg <= 60)
                                            sleepAmbientGoodCount++;
                                    }
                                    MutablePair<Double, Integer> v904 = sleepTimeSumData.getOrDefault(RawDataType.LIGHT, new MutablePair<>(0d, 0));
                                    if (v904.second > 0 && v904.first / v904.second <= 2) {
                                        sleepAmbientGoodCount++;
                                    }
                                    MutablePair<Double, Integer> v701 = sleepTimeSumData.getOrDefault(RawDataType.SOUND, new MutablePair<>(0d, 0));
                                    if (v701.second > 0) {
                                        double avg = v701.first / v701.second;
                                        if (avg >= 30 && avg <= 40)
                                            sleepAmbientGoodCount++;
                                    }
                                }

//                                if (mainSleepEvent != null) {
//                                    int index = 0;
//                                    if (groupDayReport.getSleepTime() > 0) {
//                                        float percent = groupDayReport.getSleepDeep() * 1.0f / groupDayReport.getSleepTime();
//                                        if (percent > 0.9) {
//                                            index++;
//                                        }
//                                    }
//                                    if (sleepAmbientGoodCount == 5) {
//                                        index++;
//                                    }
//                                    groupDayIndex.setISleep(index);
//                                } else {
//                                    groupDayIndex.setISleep(null);
//                                }
                                int mainSleepQuality = groupDayReport.getSleepMainQuality() == null ? 0 : groupDayReport.getSleepMainQuality();
                                if (mainSleepEvent != null) {
                                    groupDayIndex.setISleep(basePersonCalculation.getISleep(mainSleepTime, mainSleepQuality));
                                } else {
                                    groupDayIndex.setISleep(null);
                                }

                                double motionValue = total800 / basePersonCalculation.getRoomArea();

                                if (motionValue >= 1300 && motionValue <= 2000) {
                                    groupDayIndex.setIMotion(2);
                                } else if ((motionValue < 800 && motionValue > 2500)) {
                                    groupDayIndex.setIMotion(0);
                                } else {
                                    groupDayIndex.setIMotion(1);
                                }
                                int motionIndex = groupDayIndex.getIMotion();
                                groupDayIndex.setIToilet(basePersonCalculation.getIToilet(toiletUseCount, groupDayReport.getSleepToiletCount()));

//                                JSONObject info = new JSONObject();
//                                info.put("location", locationCountMap);
//                                groupDayReport.setInfo(JsonUtils.toString(info));
                                groupDayReport.setMotionCount((int) total800);
                                groupDayReport.setHomeCount((int) homeTime);
                                groupDayReport.setOutCount(goOutEvents.size());
                                groupDayReport.setOutTime(locationCountMap.getOrDefault(SpecialEventType.GO_OUT.getCode(), 0));
                                groupDayReport.setLivingCount(livingRoomCount);
                                groupDayReport.setBedCount(bedRoomCount);
                                groupDayReport.setToiletCount(toiletCount);
                                groupDayReport.setToiletUseCount(toiletUseCount);
                                groupDayReport.setKitchenCount(kitchenCount);
                                groupDayReport.setLastLocation(lastLocation);
                                groupDayReport.setShowerCount(showerCount);
                                groupDayReport.setSleepMain(mainSleep);
                                groupDayReport.setSleepMainTime(mainSleepTime);
                                groupDayReport.setSleepMainQuality(mainSleepQuality);
                                groupDayReport.setSleepNap(napSleep);
                                groupDayReport.setSleepNapTime(napSleepTime);
                                groupDayReport.setSleepMainDangerMorning(mainSleepDangerMorning);
                                groupDayReport.setCo2(typeIndex.getOrDefault(RawDataType.CO2, 0));
                                groupDayReport.setTemperature(typeIndex.getOrDefault(RawDataType.TEMPERATURE, 0));
                                groupDayReport.setHumidity(typeIndex.getOrDefault(RawDataType.HUMIDITY, 0));
                                groupDayReport.setLight(typeIndex.getOrDefault(RawDataType.LIGHT, 0));
                                groupDayReport.setSound(typeIndex.getOrDefault(RawDataType.SOUND, 0));

                                calculateEnvironment(devices, types, formatter, currentStartCalendar, currentDayEndCalendar, groupDayIndex, groupDayEnvironment);

                                //计算房间701每小时平均值
                                int[] hour701Count = {0, 0, 0};
                                for (MutablePair<Double, Integer> pair : hours701SumData.values()) {
                                    if (pair.second != 0) {
                                        double score = pair.first * 1f / pair.second;
                                        if (score > 65) {
                                            hour701Count[2]++;  //危险
                                        } else if (score >= 50 && score <= 65) {
                                            hour701Count[1]++;  //需关注
                                        } else {
                                            hour701Count[0]++;  //娘好
                                        }
                                    }
                                }
                                int hour701MaxIndex = 0;
                                for (int i = 0; i < hour701Count.length; i++) {
                                    if (hour701Count[i] > hour701Count[hour701MaxIndex]) {
                                        hour701MaxIndex = i;
                                    }
                                }

                                //计算听力分数
                                int hearingScore = 0;
                                switch (hour701MaxIndex) {
                                    case 0:
                                        hearingScore += 3;
                                        break;
                                    case 1:
                                        hearingScore += 2;
                                        break;
                                    case 2:
                                        hearingScore += 1;
                                        break;
                                }

                                float sleepHour = groupDayReport.getSleepTime() / 60f;
                                //计算听力
                                dayIcope.setHearing(basePersonCalculation.getHearingScore(goOutEvents, hearingScore, sleepHour));
                                //计算认知评分
                                dayIcope.setAd8(basePersonCalculation.getCognitionScore(goOutEvents.size(), toiletUseCount, maxKitchenDuration, sleepHour));
                                //计算视力
                                //计算光线是否较暗
                                int lightIndex = 0;
                                int[] lightIndexCount = {0, 0, 0};
                                for (Map.Entry<Integer, Double> entry : max904Data.entrySet()) {
                                    int roomType = entry.getKey();
                                    double value = entry.getValue();
                                    if (RoomType.LIVING_ROOM.getCode() == roomType) {
                                        if (value >= 50 && value <= 400) {
                                            lightIndexCount[0]++;
                                        } else if (value > 400) {
                                            lightIndexCount[1]++;
                                        } else {
                                            lightIndexCount[2]++;
                                        }
                                    } else if (RoomType.BEDROOM.getCode() == roomType) {
                                        if (value >= 50 && value <= 200) {
                                            lightIndexCount[0]++;
                                        } else if (value > 200) {
                                            lightIndexCount[1]++;
                                        } else {
                                            lightIndexCount[2]++;
                                        }
                                    } else if (RoomType.KITCHEN.getCode() == roomType) {
                                        if (value >= 100 && value <= 300) {
                                            lightIndexCount[0]++;
                                        } else if (value > 300) {
                                            lightIndexCount[1]++;
                                        } else {
                                            lightIndexCount[2]++;
                                        }
                                    } else if (RoomType.BATHROOM.getCode() == roomType) {
                                        if (value >= 50 && value <= 400) {
                                            lightIndexCount[0]++;
                                        } else if (value > 400) {
                                            lightIndexCount[1]++;
                                        } else {
                                            lightIndexCount[2]++;
                                        }
                                    }
                                }
                                if (lightIndexCount[0] == 4) {
                                    lightIndex = 3;
                                } else if (lightIndexCount[1] == 4) {
                                    lightIndex = 2;
                                } else {
                                    lightIndex = 1;
                                }
                                dayIcope.setVision(basePersonCalculation.getVisionScore(goOutEvents.size(), sleepHour, motionIndex, lightIndex));
                                //计算活动
                                dayIcope.setSppb(basePersonCalculation.getActiveScore(goOutEvents.size(), motionIndex, homeTime));
                                //计算心理
                                dayIcope.setGds15(basePersonCalculation.getPsychologyScore(goOutEvents.size(), sleepHour, motionIndex));
                                //计算营养
                                dayIcope.setMna(basePersonCalculation.getNutritionScore(kitchen_long_duration_count, sleepHour, toiletUseCount));
                                if (!notificationDayManager.calculateDailyNotifies(userInfos, groupDayReport).isEmpty()) {
                                    needNotify = true;
                                }
                                groupDayReportService.saveOrUpdate(groupDayReport);
                                groupDayIndexService.saveOrUpdate(groupDayIndex);
                                groupDayEnvironmentService.saveOrUpdate(groupDayEnvironment);
                                dayIcopeService.saveOrUpdate(dayIcope);
                                String json = objectMapper.writeValueAsString(groupDayReport);
                                int finalUserAge = userAge;
                                amqpTemplate.convertAndSend(MQConstants.Queue.Q_REPORT_MESSAGE
                                        , json,
                                        message -> {
                                            // 添加自定义 Header
                                            message.getMessageProperties().setHeader("type", 1);  //1日报
                                            message.getMessageProperties().setHeader("age", finalUserAge);
                                            message.getMessageProperties().setHeader("disease", userDisease);
                                            return message;
                                        });
                            }
                        }
                    } catch (Exception e) {
                        log.error("计算报告失败{},{}", group, currentStartCalendar, e);
                    }
                    currentStartCalendar.add(Calendar.DAY_OF_MONTH, 1);
                }
            } catch (Exception e) {
                log.error("analysisDayReport error {}", group, e);
            }
        }
        if (needNotify) {
            amqpTemplate.convertAndSend(MQConstants.Queue.Q_NOTIFICATION_MESSAGE, "", message -> {
                        message.getMessageProperties().setHeader("type", 0);
                        return message;
                    }
            );
        }
    }

    private ArrayList<GroupEvent> analysisGroupEvents(Integer groupId, List<GroupEvent> sleepEvent, List<GroupEvent> goOutEvents, SimpleDateFormat formatter, Map<Integer, Device> devicesLocationMap, ReportEventConfig reportEventConfigs, Calendar startCalendar, Calendar dayEndCalendar, Calendar endCalendar) {
        HashMap<Integer, ReportEventRule> rules = reportEventConfigs.getReportEventRules();
        ArrayList<GroupEvent> groupEvents = new ArrayList<>();
        if (rules == null || rules.isEmpty())
            return groupEvents;
        int sleepType = SleepEventType.SLEEP.toEventType(RoomType.BEDROOM);
        TimedSensorDataAggregator timedSensorDataAggregator = new TimedSensorDataAggregatorFactoryImpl()
                .rebuildAggregator(rawDataService, statWindowFactory, devicesLocationMap, reportEventConfigs, startCalendar.getTime());
        List<RawData> rawDataList = rawDataService.getDeviceMaxValueForTime(new ArrayList<>(devicesLocationMap.values()), new ArrayList<>(timedSensorDataAggregator.getTypes())
                , formatter.format(startCalendar.getTime()), formatter.format(endCalendar.getTime()));
        if (rawDataList != null && !rawDataList.isEmpty()) {
            Calendar rangeStart = Calendar.getInstance();
            rangeStart.setTime(startCalendar.getTime());
            Calendar rangeEnd = Calendar.getInstance();
            rangeEnd.setTime(endCalendar.getTime());
            Calendar calendar = Calendar.getInstance();   //每天的0点
            calendar.setTime(rangeStart.getTime());
            TimeUtils.clearTime(calendar);
            Date currentDate = calendar.getTime();
            calendar.add(Calendar.DAY_OF_MONTH, 1);
            Date nextDate = calendar.getTime();
            HashMap<Integer, GroupEvent> groupEventHashMap = new HashMap<>();  //保存事件
            //开始计算分钟数据
            int index = 0;
            while (rangeStart.before(rangeEnd)) {
                long timestamp = rangeStart.getTimeInMillis();
                for (; index < rawDataList.size(); index++) { //遍历设备添加当前设备数据
                    RawData rawData = rawDataList.get(index);
                    if (rawData.getTime().getTime() > rangeStart.getTime().getTime()) {
                        break;
                    }
                    timedSensorDataAggregator.add(timestamp, rawData.getDeviceId(), rawData.getType(), rawData.getValue(), rawData.getLastValue());
                }

                for (Map.Entry<Integer, ReportEventRule> entry : rules.entrySet()) {
                    Integer eventType = entry.getKey();
                    ReportEventRule reportEventRule = entry.getValue();
                    GroupEvent groupEvent = groupEventHashMap.get(eventType);
                    if (rangeStart.getTime().after(nextDate) && eventType != sleepType) {  //不是睡眠的话不需要统计第二天的数据
                        continue;
                    }
                    boolean isStartEvent = reportEventRule.matchStart(currentDate, rangeStart.getTime());
                    if (isStartEvent && groupEvent == null) {
                        groupEvent = new GroupEvent();
                        groupEvent.setGroupId(groupId);
                        groupEvent.setEventType(eventType);
                        groupEvent.setStartTime(rangeStart.getTime());
                        groupEventHashMap.put(eventType, groupEvent);
                    }
                    if (groupEvent != null || reportEventRule.isIgnoreStart()) {
                        if (reportEventRule.matchEnd(currentDate, rangeStart.getTime())) {
                            if (groupEvent != null) {  //没有开始的时候忽略结束的计算
                                groupEvent.setEndTime(rangeStart.getTime());
                                groupEventHashMap.remove(eventType);
                                if (TimeUtils.durationGreaterOrEqual(groupEvent.getStartTime(), groupEvent.getEndTime(),
                                        reportEventRule.getMinDurationMinutes())) {
                                    groupEvents.add(groupEvent);
                                    if (eventType == sleepType) {    //添加到睡眠里头
                                        sleepEvent.add(groupEvent);
                                    }
                                }
                            }
                        }
                    }
                }
                rangeStart.add(Calendar.MINUTE, 1);
            }
            if (!groupEvents.isEmpty())
                groupEventService.saveOrUpdateBatch(groupEvents);
            return groupEvents;
        }
        return groupEvents;
    }

    private double analysisDayRawData(GroupDayReport groupDayReport, HashMap<Integer, Float> sleepConfig
            , List<Device> devices, ArrayList<Integer> types, SimpleDateFormat formatter
            , Calendar currentStartCalendar, Calendar currentDayEndCalendar, Calendar currentEndCalendar, HashMap<String, Integer> devicesIdsMap, List<GroupEvent> mainSleepEvents, GroupEvent mainSleepEvent
            , HashMap<Integer, MutablePair<Double, Integer>> sleepTimeSumData, HashMap<Integer, MutablePair<Double, Integer>> hours701SumData, HashMap<Integer, Double> max904Data, Integer lastLocation, HashMap<Integer, Integer> typeIndex
            , List<GroupEvent> goOutEvents) {
        //查询一整天的数据
        List<RawData> rawDataList = rawDataService.getDeviceMaxValueForTime(devices, types
                , formatter.format(currentStartCalendar.getTime()), formatter.format(currentEndCalendar.getTime()));
        double total800 = 0;
        //睡眠时间
        int sleepTimeTotal = 0;
        int sleepGroupSize = 0;
        int sleepInGroup = 0;
        int sleepCycleCount = 0;
        int sleepToiletCount = 0;
        int sleepKitchenCount = 0;
        int sleepLivingCount = 0;
        int sleepLight = 0;
        int sleepDeep = 0;
        int sleepBad = 0;
        int bigMotionMinute = 0;
        int bigMotionInMinuteCount = 0;
        int motionBigMinuteCount = 0;
        int sleepBigMotion = 0;
        int toiletMinuteLight = 0;  //保留厕所灯光大于10的次数
        boolean inToiletVisit = false;
        int sleepToiletLightCount = 0;
        Date date = null;
        HashMap<Integer, HashMap<Integer, MutablePair<Double, Integer>>> hoursTypeValue = new HashMap<>();
        HashMap<Integer, MutablePair<Integer, Float>> sleep800 = new HashMap<>();
        int goOutCountIndex = 0;
        int goOutMinuteCount = 0;
        int cookMark = 0;
        Calendar hourCalendar = Calendar.getInstance();
        GroupEvent currentGoOutEvent = null;
        if (!goOutEvents.isEmpty()) {
            currentGoOutEvent = goOutEvents.get(goOutCountIndex);
            goOutMinuteCount = currentGoOutEvent.getDurationMinutes();
            if (currentGoOutEvent.getStartTime().getTime() < currentDayEndCalendar.getTimeInMillis())  //只统计当天的
                cookMark = updateGoOutCooking(currentGoOutEvent, cookMark);
        }
        ConditionSatisfiedCounter cookBigMotionCount = new ConditionSatisfiedCounter(8);
        long sleepWakeBefore15MinuteTime = mainSleepEvent == null ? 0 : mainSleepEvent.getEndTime().getTime() - 15 * 60_000L;
        HashMap<Integer, MutableTriple<Integer, Float, Float>> sleepWakeValue = new HashMap<>();
        if (rawDataList != null && !rawDataList.isEmpty()) {
            for (RawData rawData : rawDataList) {
                Integer roomType = devicesIdsMap.get(rawData.getDeviceId());
                boolean isSameMinute = TimeUtils.isSameMinute(date, rawData.getTime());   //是否是相同分钟
                boolean isContinuousMinute = isSameMinute || (date != null && TimeUtils.isDiffOneMinute(date, rawData.getTime()));  //是否是连续的分钟
                date = rawData.getTime();
                if (roomType != null) {
                    hourCalendar.setTime(rawData.getTime());
                    int hour = hourCalendar.get(Calendar.HOUR_OF_DAY);
                    int minute = hourCalendar.get(Calendar.MINUTE);
                    if (rawData.getTime().getTime() < currentDayEndCalendar.getTimeInMillis()) {  //只统计当天的数据
                        if (rawData.getType() == RawDataType.MOTION) {
                            total800 += rawData.getValue();
                            if (!isSameMinute) {
                                //判断是否进入下一次外出
                                if (currentGoOutEvent != null && rawData.getTime().getTime() >= currentGoOutEvent.getEndTime().getTime()) {
                                    goOutCountIndex++;
                                    if (goOutCountIndex < goOutEvents.size()) {  //还有外出数据取下一个
                                        currentGoOutEvent = goOutEvents.get(goOutCountIndex);
                                        goOutMinuteCount += currentGoOutEvent.getDurationMinutes();
                                        updateGoOutCooking(currentGoOutEvent, cookMark);
                                    } else {
                                        currentGoOutEvent = null;
                                    }
                                }
                            }
                            if (currentGoOutEvent == null ||
                                    rawData.getTime().getTime() < currentGoOutEvent.getStartTime().getTime()
                                    || rawData.getTime().getTime() > currentGoOutEvent.getEndTime().getTime()) {  //不在外出里面
                                //计算大小motion
                                if (!isSameMinute) {
                                    boolean isBigMotion = bigMotionInMinuteCount > 0;
                                    if (isBigMotion) {
                                        bigMotionMinute++;
                                    }
                                    cookMark = updateNormalCooking(cookBigMotionCount, cookMark, rawData.getTime(), isBigMotion);
                                    bigMotionInMinuteCount = 0;
                                }
                                if (roomType != RoomType.NONE.getCode() && roomType != RoomType.ENTRANCE.getCode()) {
                                    if (rawData.getValue() > 5) {
                                        bigMotionInMinuteCount++;
                                    }
                                }
                            }
                        }
                        //只统计房间跟客厅的CO2和声音
                        if ((roomType == RoomType.BEDROOM.getCode() || roomType == RoomType.LIVING_ROOM.getCode()) && (rawData.getType() == RawDataType.CO2 || rawData.getType() == RawDataType.SOUND)) {
                            MutablePair<Double, Integer> hoursValue = hoursTypeValue.computeIfAbsent(rawData.getType(), k -> new HashMap<>())
                                    .computeIfAbsent(hour, k -> new MutablePair<>(0d, 0));
                            hoursValue.first += rawData.getValue();
                            hoursValue.second++;
                        }
                        //只统计LastLocation的光度
                        if (Objects.equals(rawData.getType(), lastLocation) || rawData.getType() == RawDataType.LIGHT) {
                            MutablePair<Double, Integer> hoursValue = hoursTypeValue.computeIfAbsent(rawData.getType(), k -> new HashMap<>())
                                    .computeIfAbsent(hour, k -> new MutablePair<>(0d, 0));
                            hoursValue.first += rawData.getValue();
                            hoursValue.second++;
                        }
                        //统计四个房间的温度和湿度
                        if (rawData.getType() == RawDataType.TEMPERATURE || rawData.getType() == RawDataType.HUMIDITY) {
                            MutablePair<Double, Integer> hoursValue = hoursTypeValue.computeIfAbsent(rawData.getType(), k -> new HashMap<>())
                                    .computeIfAbsent(hour, k -> new MutablePair<>(0d, 0));
                            hoursValue.first += rawData.getValue();
                            hoursValue.second++;
                        }
                        //只取卧室跟客厅的分贝
                        if (rawData.getType() == RawDataType.SOUND && (roomType == RoomType.LIVING_ROOM.getCode() || roomType == RoomType.BEDROOM.getCode())) {
                            MutablePair<Double, Integer> hoursValue = hoursTypeValue.computeIfAbsent(rawData.getType(), k -> new HashMap<>())
                                    .computeIfAbsent(hour, k -> new MutablePair<>(0d, 0));
                            hoursValue.first += rawData.getValue();
                            hoursValue.second++;

                            MutablePair<Double, Integer> v = hours701SumData.computeIfAbsent(hour, k -> new MutablePair<>(0d, 0));
                            v.first += rawData.getValue();
                            v.second++;
                        }
                        //统计夜间时间的光线904
                        if (rawData.getType() == RawDataType.LIGHT && hour >= 17) {
                            double value = max904Data.getOrDefault(roomType, 0d);
                            if (rawData.getValue() > value)
                                max904Data.put(roomType, (double) rawData.getValue());
                        }
                    }
                    //判断睡眠时间数据
                    if (mainSleepEvent != null && rawData.getTime().getTime() >= mainSleepEvent.getStartTime().getTime() && rawData.getTime().getTime() <= mainSleepEvent.getEndTime().getTime()) {
                        if (!isSameMinute) {
                            sleepTimeTotal++;
                            sleepGroupSize++;
                            if (motionBigMinuteCount > 0) {
                                sleepBigMotion++;
                            }
                            motionBigMinuteCount = 0;
                        }
                        //计算大小motion
                        if (rawData.getType() == RawDataType.MOTION && rawData.getValue() != null && rawData.getValue() > 5 &&
                                roomType != RoomType.NONE.getCode() && roomType != RoomType.ENTRANCE.getCode()) {
                            motionBigMinuteCount++;
                        }
                        if (roomType == RoomType.BEDROOM.getCode()) {
                            if (rawData.getType() == RawDataType.TEMPERATURE || rawData.getType() == RawDataType.HUMIDITY
                                    || rawData.getType() == RawDataType.LIGHT
                                    || rawData.getType() == RawDataType.CO2
                                    || rawData.getType() == RawDataType.SOUND) {
                                MutablePair<Double, Integer> v = sleepTimeSumData.computeIfAbsent(rawData.getType(), k -> new MutablePair<>(0d, 0));
                                v.first += rawData.getValue();
                                v.second++;
                            }
                        }
                        if (rawData.getType() == RawDataType.MOTION) {
                            if (roomType == RoomType.BEDROOM.getCode()) {
                                if (rawData.getValue() >= 0 && rawData.getValue() <= 5) {
                                    sleepInGroup++;
                                    sleepDeep++;
                                } else {
                                    sleepInGroup = 0;
                                }
                                if (rawData.getValue() > 5 && rawData.getValue() <= 17) {
                                    sleepLight++;
                                } else if (rawData.getValue() > 17) {
                                    sleepBad++;
                                }
                                if (sleepGroupSize == 90) {
                                    if (sleepInGroup >= 45) {
                                        sleepCycleCount++;
                                    }
                                    // 重置组计数器
                                    sleepGroupSize = 0;
                                    sleepInGroup = 0;
                                }
                            } else {
                                MutablePair<Integer, Float> count = sleep800.computeIfAbsent(roomType, integer -> new MutablePair<>(0, 0f));
                                if (isSameMinute) {
                                    if (rawData.getValue() > sleepConfig.getOrDefault(roomType, 0f)) {
                                        count.first++;
                                        count.second = rawData.getValue();
                                    } else {
                                        count.first = 0;
                                        count.second = 0f;
                                    }
                                } else {
                                    Integer maxRoom = null;
                                    Float maxValue = null;
                                    int maxCount = 0;
                                    for (Map.Entry<Integer, MutablePair<Integer, Float>> entry : sleep800.entrySet()) {
                                        MutablePair<Integer, Float> c = entry.getValue();
                                        if (c.first >= 2) {
                                            if (maxRoom == null || c.second > maxValue) {
                                                maxRoom = roomType;
                                                maxValue = c.second;
                                                maxCount = c.first;
                                            }
                                        }
                                    }
                                    if (maxRoom != null) {
                                        if (maxCount == 2) {   //首次满足2分钟时候统计次数
                                            if (maxRoom == RoomType.LIVING_ROOM.getCode()) {
                                                sleepLivingCount++;
                                            } else if (maxRoom == RoomType.KITCHEN.getCode()) {
                                                sleepKitchenCount++;
                                            } else if (maxRoom == RoomType.BATHROOM.getCode()) {
                                                sleepToiletCount++;
                                                toiletMinuteLight = Math.min(toiletMinuteLight, 2);
                                                inToiletVisit = true;
                                            }
                                        }
                                        if (inToiletVisit && maxRoom != RoomType.BATHROOM.getCode()) {   //重置之前的灯光
                                            if (toiletMinuteLight > 0) {  //只有持续活跃才不会被置为0
                                                sleepToiletLightCount++;
                                            }
                                            inToiletVisit = false;
                                            toiletMinuteLight = 0;
                                        }
                                    }
                                    if (rawData.getValue() > sleepConfig.getOrDefault(roomType, 0f)) {
                                        count.first++;
                                        count.second = rawData.getValue();
                                    } else {
                                        count.first = 0;
                                        count.second = 0f;
                                    }
                                }
                            }
                        }
                        if (roomType == RoomType.BATHROOM.getCode() && rawData.getType() == RawDataType.LIGHT) {  //判断厕所的灯光
                            if (rawData.getValue() > 10)
                                toiletMinuteLight++;
                        }
                        if (roomType == RoomType.BATHROOM.getCode()
                                && (rawData.getType() == RawDataType.SOUND || rawData.getType() == RawDataType.LIGHT)
                                && rawData.getTime().getTime() >= sleepWakeBefore15MinuteTime) {
                            MutableTriple<Integer, Float, Float> count = sleepWakeValue.computeIfAbsent(rawData.getType(), integer -> new MutableTriple<>(0, 0f, 0f));
                            count.first++;
                            count.second += rawData.getValue();
                            if (rawData.getType() > count.third) {
                                count.third = rawData.getValue();
                            }
                        }
                    }
                }
            }
            int sleepWakeType = 0;
            MutableTriple<Integer, Float, Float> wakeSound = sleepWakeValue.get(RawDataType.SOUND);
            if (wakeSound != null && wakeSound.first > 0) {
                float avg = wakeSound.second / wakeSound.first;
                if (wakeSound.third >= avg * 1.1f) {
                    sleepWakeType |= 1;
                }
            }
            MutableTriple<Integer, Float, Float> wakeLight = sleepWakeValue.get(RawDataType.LIGHT);
            if (wakeLight != null && wakeLight.first > 0) {
                float avg = wakeLight.second / wakeLight.first;
                if (wakeLight.third >= avg + 3) {
                    sleepWakeType |= 2;
                }
            }
            int mainSleepQuality = 0;
            int sleepWakeCount = 0;
            if (sleepTimeTotal > 0) {
                mainSleepQuality = (sleepTimeTotal - sleepBigMotion) * 100 / sleepTimeTotal;
                sleepWakeCount = mainSleepEvents.size() - 1 + sleepToiletCount;
            }
            groupDayReport.setSleepMainQuality(mainSleepQuality);
            groupDayReport.setSleepToiletLightCount(sleepToiletLightCount);
            groupDayReport.setSleepTime(sleepTimeTotal);
            groupDayReport.setSleepWakeCount(sleepWakeCount);
            groupDayReport.setSleepCycleCount(sleepCycleCount);
            groupDayReport.setSleepToiletCount(sleepToiletCount);
            groupDayReport.setSleepLivingCount(sleepLivingCount);
            groupDayReport.setSleepKitchenCount(sleepKitchenCount);
            groupDayReport.setSleepBad(sleepBad);
            groupDayReport.setSleepLight(sleepLight);
            groupDayReport.setSleepDeep(sleepDeep);
            groupDayReport.setDayCookMark(cookMark);
            groupDayReport.setMotionInHomeCount(bigMotionMinute);
            groupDayReport.setSleepEndType(sleepWakeType);
            //计算co2每小时的平均值
            HashMap<Integer, MutablePair<Double, Integer>> hoursCO2 = hoursTypeValue.get(RawDataType.CO2);
            int[] co2Count = new int[]{0, 0, 0};
            if (hoursCO2 != null) {
                for (Map.Entry<Integer, MutablePair<Double, Integer>> entry : hoursCO2.entrySet()) {
                    MutablePair<Double, Integer> value = entry.getValue();
                    if (value.second > 0) {
                        double avg = value.first / value.second;
                        if (avg < 1000) {
                            co2Count[0]++;
                        } else if (avg >= 1000 && avg < 1500) {
                            co2Count[1]++;
                        } else {
                            co2Count[2]++;
                        }
                    }
                }
                int max = -1;
                for (int i = 0; i < co2Count.length; i++) {
                    if (co2Count[i] > max) {
                        max = co2Count[i];
                        typeIndex.put(RawDataType.CO2, i + 1);
                    }
                }
            }
            //计算每日温度
            HashMap<Integer, MutablePair<Double, Integer>> hoursTemperature = hoursTypeValue.get(RawDataType.TEMPERATURE);
            int[] temperatureCount = new int[]{0, 0, 0};
            if (hoursTemperature != null) {
                for (Map.Entry<Integer, MutablePair<Double, Integer>> entry : hoursTemperature.entrySet()) {
                    MutablePair<Double, Integer> value = entry.getValue();
                    if (value.second > 0) {
                        double avg = value.first / value.second;
                        if (avg < 24) {
                            temperatureCount[2]++;
                        } else if (avg > 26) {
                            temperatureCount[1]++;
                        } else {
                            temperatureCount[0]++;
                        }
                    }
                }
                int max = -1;
                for (int i = 0; i < temperatureCount.length; i++) {
                    if (temperatureCount[i] > max) {
                        max = temperatureCount[i];
                        typeIndex.put(RawDataType.TEMPERATURE, i + 1);
                    }
                }
            }
            //计算每日湿度
            HashMap<Integer, MutablePair<Double, Integer>> hoursHumidity = hoursTypeValue.get(RawDataType.HUMIDITY);
            int[] humidityCount = new int[]{0, 0, 0};
            if (hoursHumidity != null) {
                for (Map.Entry<Integer, MutablePair<Double, Integer>> entry : hoursHumidity.entrySet()) {
                    MutablePair<Double, Integer> value = entry.getValue();
                    if (value.second > 0) {
                        double avg = value.first / value.second;
                        if (avg < 0.40) {
                            humidityCount[2]++;
                        } else if (avg > 0.60) {
                            humidityCount[1]++;
                        } else {
                            humidityCount[0]++;
                        }
                    }
                }
                int max = -1;
                for (int i = 0; i < humidityCount.length; i++) {
                    if (humidityCount[i] > max) {
                        max = humidityCount[i];
                        typeIndex.put(RawDataType.HUMIDITY, i + 1);
                    }
                }
            }
            //计算光线
            HashMap<Integer, MutablePair<Double, Integer>> hoursLight = hoursTypeValue.get(RawDataType.LIGHT);
            int[] lightCount = new int[]{0, 0, 0};
            if (hoursLight != null) {
                for (Map.Entry<Integer, MutablePair<Double, Integer>> entry : hoursLight.entrySet()) {
                    MutablePair<Double, Integer> value = entry.getValue();
                    if (value.second > 0) {
                        double avg = value.first / value.second;
                        if (avg < 390) {
                            lightCount[2]++;
                        } else if (avg > 140) {
                            lightCount[1]++;
                        } else {
                            lightCount[0]++;
                        }
                    }
                }
                int max = -1;
                for (int i = 0; i < lightCount.length; i++) {
                    if (lightCount[i] > max) {
                        max = lightCount[i];
                        typeIndex.put(RawDataType.LIGHT, i + 1);
                    }
                }
            }
            //计算声音
            HashMap<Integer, MutablePair<Double, Integer>> hoursSound = hoursTypeValue.get(RawDataType.SOUND);
            int[] soundCount = new int[]{0, 0};
            if (hoursSound != null) {
                for (Map.Entry<Integer, MutablePair<Double, Integer>> entry : hoursSound.entrySet()) {
                    MutablePair<Double, Integer> value = entry.getValue();
                    if (value.second > 0) {
                        double avg = value.first / value.second;
                        if (avg < 50) {
                            soundCount[0]++;
                        } else {
                            soundCount[1]++;
                        }
                    }
                }
                int max = -1;
                for (int i = 0; i < soundCount.length; i++) {
                    if (soundCount[i] > max) {
                        max = soundCount[i];
                        typeIndex.put(RawDataType.SOUND, i + 1);
                    }
                }
            }
        }
        return total800;
    }

    private void calculateEnvironment(List<Device> devices, ArrayList<Integer> types, SimpleDateFormat formatter, Calendar currentStartCalendar, Calendar currentDayEndCalendar, GroupDayIndex groupDayIndex, GroupDayEnvironment groupDayEnvironment) {
        List<RawData> hourMaxData = rawDataService.getDeviceHourMaxValueForTime(devices, types, formatter.format(currentStartCalendar.getTime()), formatter.format(currentDayEndCalendar.getTime()));
        int[] hourMaxCount = new int[]{0, 0, 0, 0, 0};
        int[] hourMaxGoodCount = new int[]{0, 0, 0, 0, 0};
        if (!hourMaxData.isEmpty()) {
            int goodCount = 0;
            int count = 0;
            for (RawData data : hourMaxData) {
                Float value = data.getValue();
                if (value != null) {
                    count++;
                    switch (data.getType()) {
                        case RawDataType.CO2:
                            hourMaxCount[0]++;
                            if (value < 5116199) {
                                goodCount++;
                                hourMaxGoodCount[0]++;
                            }
                            break;
                        case RawDataType.TEMPERATURE:
                            hourMaxCount[1]++;
                            if (value >= 38 && value <= 42) {
                                goodCount++;
                                hourMaxGoodCount[1]++;
                            }
                            break;
                        case RawDataType.HUMIDITY:
                            hourMaxCount[2]++;
                            if (value * 100 >= 0.05 && value * 100 <= 0.35) {
                                goodCount++;
                                hourMaxGoodCount[2]++;
                            }
                            break;
                        case RawDataType.SOUND:
                            hourMaxCount[3]++;
                            if (value >= 3.9 && value <= 5.1) {
                                goodCount++;
                                hourMaxGoodCount[3]++;
                            }
                            break;
                        case RawDataType.LIGHT:
                            hourMaxCount[4]++;
                            if (value > 50) {
                                goodCount++;
                                hourMaxGoodCount[4]++;
                            }
                            break;
                    }
                }
            }
            if (hourMaxCount[0] != 0) {  //101
                groupDayEnvironment.setT101(hourMaxGoodCount[0] * 1f / hourMaxCount[0]);
            } else {
                groupDayEnvironment.setT101(0f);
            }
            if (hourMaxCount[1] != 0) {  //501
                groupDayEnvironment.setT501(hourMaxGoodCount[1] * 1f / hourMaxCount[1]);
            } else {
                groupDayEnvironment.setT501(0f);
            }
            if (hourMaxCount[2] != 0) {  //201
                groupDayEnvironment.setT201(hourMaxGoodCount[2] * 1f / hourMaxCount[2]);
            } else {
                groupDayEnvironment.setT201(0f);
            }
            if (hourMaxCount[3] != 0) {  //701
                groupDayEnvironment.setT701(hourMaxGoodCount[3] * 1f / hourMaxCount[3]);
            } else {
                groupDayEnvironment.setT701(0f);
            }
            if (hourMaxCount[4] != 0) {  //904
                groupDayEnvironment.setT904(hourMaxGoodCount[4] * 1f / hourMaxCount[4]);
            } else {
                groupDayEnvironment.setT904(0f);
            }
            int iEnvironment = (int) ((groupDayEnvironment.getT101() + groupDayEnvironment.getT201() + groupDayEnvironment.getT501()
                    + groupDayEnvironment.getT701() + groupDayEnvironment.getT904()) / 5.0f * 100);
            groupDayIndex.setIEnvironment(iEnvironment);
        } else {
            groupDayIndex.setIEnvironment(null);
        }
    }

    private int updateGoOutCooking(GroupEvent goOutEvent, int cookMark) {
        if (goOutEvent == null)
            return cookMark;

        Date start = goOutEvent.getStartTime();
        Date end = goOutEvent.getEndTime();
        if (start == null || end == null)
            return cookMark;

        // 早餐 06:00 ~ 10:00，最低位 bit0
        if ((cookMark & 1) == 0 &&
                TimeUtils.hasMinutesWithinPeriod(start, end, 6, 0, 10, 0, 30)) {
            cookMark |= 1;   // 打开 bit0
        }
        // 午餐 11:00 ~ 14:00，bit1
        if ((cookMark & 2) == 0 &&
                TimeUtils.hasMinutesWithinPeriod(start, end, 11, 0, 14, 0, 30)) {
            cookMark |= 2;
        }
        // 晚餐 17:00 ~ 21:30，bit2
        if ((cookMark & 4) == 0 &&
                TimeUtils.hasMinutesWithinPeriod(start, end, 17, 0, 21, 30, 30)) {
            cookMark |= 4;
        }
        return cookMark;
    }

    private int updateNormalCooking(ConditionSatisfiedCounter counter,
                                    int cookMark, Date time, boolean isBigMotion) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(time);
        int hour = cal.get(Calendar.HOUR_OF_DAY);
        int minute = cal.get(Calendar.MINUTE);

        int matchedBit = 0;

        if (hour >= 6 && hour < 10) {
            matchedBit = 1;    // 早餐
        } else if (hour >= 11 && hour < 14) {
            matchedBit = 2;    // 午餐
        } else if (hour >= 17 && (hour < 21 || (hour == 21 && minute <= 30))) {
            matchedBit = 4;    // 晚餐
        }

        if (matchedBit == 0) {
            counter.reset();
            return cookMark;
        }

        if ((cookMark & matchedBit) != 0) {
            return cookMark;
        }
        counter.add(isBigMotion);
        if (counter.isSatisfied(5)) {
            cookMark |= matchedBit;
        }
        return cookMark;
    }

}
