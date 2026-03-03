package com.hotel.analysis.controller;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.hotel.analysis.core.cache.EventDataWindows;
import com.hotel.analysis.core.cache.window.StatWindowFactory;
import com.hotel.analysis.core.data.TimedSensorDataAggregator;
import com.hotel.analysis.core.data.TimedSensorDataAggregatorFactoryImpl;
import com.hotel.analysis.core.event.*;
import com.hotel.analysis.core.model.RoomConfig;
import com.hotel.analysis.service.*;
import com.hotel.api.analysis.AnalysisControllerApi;
import com.hotel.common.constants.MQConstants;
import com.hotel.common.utils.JsonUtils;
import com.hotel.common.utils.TimeUtils;
import com.hotel.model.nxt.RawData;
import com.hotel.model.user.*;
import com.hotel.model.user.analysis.SpecialEventType;
import lombok.extern.slf4j.Slf4j;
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
public class AnalysisController implements AnalysisControllerApi {

    static final String TASK_LOCK_KEY_DEAL_DATA = "DealDataAnalysis";

    @Autowired
    private AmqpTemplate amqpTemplate;
    @Autowired(required = false)
    private RedissonClient redisson;
    @Autowired
    private TaskScheduler taskScheduler;

    @Autowired
    private GroupEventDataService groupEventDataService;
    @Autowired
    private GroupEventService groupEventService;
    @Autowired
    private DeviceGroupService deviceGroupService;
    @Autowired
    private RawDataService rawDataService;
    @Autowired
    private DeviceService deviceService;
    @Autowired
    UserDeviceGroupService userDeviceGroupService;
    @Autowired
    UserInfoService userInfoService;
    @Autowired
    private SpecialEventContextManager specialEventContextManager;
    @Autowired
    StatWindowFactory statWindowFactory;
    @Autowired
    EventDispatcher eventDispatcher;

    @PostConstruct
    public void init() {
        //首次启动3分钟后执行一次
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        try {
//            Date startTime = formatter.parse("2026-01-22 10:40:00");
//            dealDataAnalysis(startTime, null);
            Date startTime = null;
            taskScheduler.schedule(() -> dealDataAnalysis(startTime, null)
                    , new Date(System.currentTimeMillis() + 180_000));
        } catch (Exception ignore) {
        }

    }

    @Scheduled(cron = "0 0/15 * * * ?")
    public void dealDataAnalysisTask() {
        RLock lock = redisson.getLock(TASK_LOCK_KEY_DEAL_DATA);
        boolean res = false;
        try {
            res = lock.tryLock(2, 20, TimeUnit.MINUTES);  //最多等待2分钟，持有20分钟的锁
            if (res) {
                dealDataAnalysis(null, null);
            }
        } catch (Exception e) {
            log.error("DealDataAnalysis Error", e);
        } finally {
            if (res)
                lock.unlock();
        }
    }


    /**
     * 分析数据
     *
     * @param startTime 没有数据时候的开始时间
     * @param endTime   结束时间
     */
    private void dealDataAnalysis(Date startTime, Date endTime) {
        try {
            if (startTime != null) {
                Calendar s = Calendar.getInstance();
                s.setTime(startTime);
                s.set(Calendar.SECOND, 0);
                s.set(Calendar.MILLISECOND, 0);
                startTime = s.getTime();
            }
            Calendar taskEndCalendar = Calendar.getInstance();
            if (endTime != null) {
                taskEndCalendar.setTime(endTime);
            }
            SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:00");
            log.info("DealDataAnalysis Start time{}, end range time{}", Calendar.getInstance().getTime()
                    , taskEndCalendar.getTime());
            taskEndCalendar.add(Calendar.MINUTE, -3);  //给3分钟冗余时间，防止数据还没写入
            taskEndCalendar.set(Calendar.SECOND, 0);//当前分钟还未结束不能参与计算,设置为当前分钟0秒0毫秒
            taskEndCalendar.set(Calendar.MILLISECOND, 0);

            List<DeviceGroup> groups = deviceGroupService.list();
            if (groups != null && !groups.isEmpty()) {
                for (DeviceGroup group : groups) {   //开始计算设备组的数据
                    try {
                        String configStr = group.getConfig();
                        if (StringUtils.isNotBlank(configStr)) {
                            GroupConfig groupConfig = JsonUtils.toBean(configStr, GroupConfig.class);
                            if (groupConfig != null) {
                                //根据配置文件获取设备计算数据
                                ArrayList<RoomConfig> roomConfigs = new ArrayList<>();
                                for (GroupConfig.DeviceConfig device : groupConfig.getDevicesInfo()) {
                                    RoomConfig roomConfig = RoomConfig.toRoomConfig(device);
                                    if (roomConfig != null)
                                        roomConfigs.add(roomConfig);
                                }
                                if (roomConfigs.isEmpty()) {  //没有设备直接跳过
                                    continue;
                                }
                                Date taskStartCanlendar = startTime;
                                //获取当前设备组最后一次分析的数据
                                if (taskStartCanlendar == null) {
                                    taskStartCanlendar = groupEventDataService.getLastGroupAnalysisDataTime(group.getId());
                                    //没有数据时候从前一天开始初始化
                                    if (taskStartCanlendar == null)
                                        taskStartCanlendar = TimeUtils.getDateByDayStartOffset(taskEndCalendar.getTime(), -2);
                                    else {
                                        Calendar c = Calendar.getInstance();
                                        c.setTime(taskStartCanlendar);
                                        c.add(Calendar.MINUTE, 1); //从下一分钟开始
                                        taskStartCanlendar = c.getTime();
                                    }
                                }
                                //获取当前组的设备信息
                                List<Device> groupDevices = deviceService.selectByDeviceGroupId(group.getId());
                                if (groupDevices == null || groupDevices.isEmpty()) {  //没有设备直接跳过
                                    continue;
                                }
                                HashMap<String, Integer> devicesIdsMap = new HashMap<>();
                                for (GroupConfig.DeviceConfig config : groupConfig.getDevicesInfo()) {
                                    if (config.getLocationType() != 0 && StringUtils.isNotBlank(config.getDeviceId())) {
                                        devicesIdsMap.put(config.getDeviceId(), config.getLocationType());
                                    }
                                }
                                HashMap<Integer, Device> devicesLocationMap = new HashMap<>();
                                for (Device device : groupDevices) {
                                    Integer location = devicesIdsMap.get(device.getDeviceId());
                                    if (location != null) {
                                        devicesLocationMap.put(location, device);
                                    }
                                }
                                UserDeviceGroup userDeviceGroup = userDeviceGroupService.selectByGroupId(group.getId());
                                List<UserInfo> userInfos = new ArrayList<>();
                                if (userDeviceGroup != null && userDeviceGroup.getUserId() != null) {
                                    userInfos = userInfoService.getByUserId(userDeviceGroup.getUserId());
                                }
                                //清理旧数据
                                groupEventDataService.deleteGroupAnalysisData(group.getId(), taskStartCanlendar, taskEndCalendar.getTime());
                                groupEventService.removeByGroupId(group.getId(), taskStartCanlendar, taskEndCalendar.getTime());
                                Calendar currentTaskStartCalendar = Calendar.getInstance();
                                //设置开始时间
                                currentTaskStartCalendar.setTime(taskStartCanlendar);
                                //获取当前设备缓存的上下文事件
                                SpecialEventContext eventContext = specialEventContextManager.loadContext(group.getId(), currentTaskStartCalendar);
                                //用于保存最近数据的窗口 TODO:这里可能需要根据历史数据纠正一下eventContext
                                EventDataWindows recentData = new EventDataWindows();
                                SpecialEventRuleRegistry specialEventRuleRegistry = SpecialEventRuleRegistry.toSpecialEventRuleRegistry(group.getId(), groupConfig.getSpecialEvents());
                                SpecialEventEngine specialEventEngine = new SpecialEventEngine(new SpecialEventEvaluator(specialEventRuleRegistry), eventDispatcher);
                                //恢复数据窗口
                                TimedSensorDataAggregator timedSensorDataAggregator = new TimedSensorDataAggregatorFactoryImpl()
                                        .rebuildAggregator(eventContext, specialEventRuleRegistry, rawDataService, statWindowFactory, devicesLocationMap, roomConfigs, currentTaskStartCalendar.getTime());
                                while (currentTaskStartCalendar.getTime().getTime() < taskEndCalendar.getTime().getTime()) {
                                    List<GroupEventData> groupAnalysisList = new ArrayList<>();
                                    Calendar rangeStart = Calendar.getInstance();
                                    rangeStart.setTime(currentTaskStartCalendar.getTime());
                                    Calendar rangeEnd = Calendar.getInstance();
                                    rangeEnd.setTime(currentTaskStartCalendar.getTime());
                                    rangeEnd.add(Calendar.HOUR_OF_DAY, 1);//防止数据量过大，每次最多计算1小时取一次
                                    if (rangeEnd.getTime().getTime() > taskEndCalendar.getTime().getTime()) { //不超过当前时间
                                        rangeEnd.setTime(taskEndCalendar.getTime());
                                    }
                                    //获取设备所有Type每分钟的MAX数据
                                    List<RawData> maxDataList = rawDataService.getDeviceMaxValueForTime(groupDevices
                                            , formatter.format(rangeStart.getTime())
                                            , formatter.format(rangeEnd.getTime()));
                                    if (maxDataList == null || maxDataList.isEmpty()) {//没有数据直接跳过
                                        currentTaskStartCalendar = rangeEnd;
                                        continue;  //忽略这次，正常应该要跳过的
                                    }
                                    //开始计算分钟数据
                                    int index = 0;
                                    while (rangeStart.getTime().getTime() < rangeEnd.getTime().getTime()) {
                                        long timestamp = rangeStart.getTimeInMillis();
                                        GroupEventData groupEventData = new GroupEventData();
                                        groupEventData.setGroupId(group.getId());
                                        groupEventData.setTime(rangeStart.getTime());
                                        for (; index < maxDataList.size(); index++) { //遍历设备添加当前设备数据
                                            RawData rawData = maxDataList.get(index);
                                            if (rawData.getTime().getTime() > rangeStart.getTime().getTime()) {
                                                break;
                                            }
                                            timedSensorDataAggregator.add(timestamp, rawData.getDeviceId(), rawData.getType(), rawData.getValue(), rawData.getLastValue());
                                        }
                                        RoomConfig roomConfig = null;
                                        float score = 0;
                                        for (RoomConfig room : roomConfigs) {
                                            float curScore = room.getRule().generateActiveScore(timestamp);
                                            if (curScore > 0) {
                                                if (curScore > score) {
                                                    score = curScore;
                                                    roomConfig = room;
                                                } else if (curScore == score &&
                                                        (timedSensorDataAggregator.getCurrentLastTotal(timestamp, room.getDeviceId()).orElse(0f)
                                                                > timedSensorDataAggregator.getCurrentLastTotal(timestamp, roomConfig.getDeviceId()).orElse(0f))) {
                                                    roomConfig = room;
                                                }
                                            }
                                        }
                                        if (roomConfig != null) {
                                            groupEventData.setEventType(roomConfig.getEventType(timestamp, rangeStart.get(Calendar.HOUR_OF_DAY)));
                                        } else {
                                            groupEventData.setEventType(SpecialEventType.NORMAL.getCode());
                                        }
                                        groupAnalysisList.add(groupEventData);
                                        recentData.addData(groupEventData);
                                        specialEventEngine.evaluateGroupEvents(eventContext, rangeStart.getTime(), recentData);
                                        specialEventEngine.evaluateGroupNotify(eventContext, userInfos, rangeStart.getTime());
                                        rangeStart.add(Calendar.MINUTE, 1);
                                    }
                                    if (!groupAnalysisList.isEmpty()) {
                                        groupEventDataService.saveOrUpdateBatch(groupAnalysisList);
                                    }
                                    currentTaskStartCalendar = rangeEnd;
                                }
                                specialEventContextManager.saveContext(eventContext);
                            }
                        }
                    } catch (Exception e) {
                        log.error("DealDataAnalysis Error groupId:{} groupName:{}", group.getId(), group.getName(), e);
                    }
                }
            }
        } catch (Exception e) {
            log.error("DealDataAnalysis Error", e);
        }
        //触发一次通知检测
        amqpTemplate.convertAndSend(MQConstants.Queue.Q_NOTIFICATION_MESSAGE, "", message -> {
                    message.getMessageProperties().setHeader("type", 0);
                    return message;
                }
        );
        log.info("DealDataAnalysis End time{}", Calendar.getInstance().getTime());
    }

}


