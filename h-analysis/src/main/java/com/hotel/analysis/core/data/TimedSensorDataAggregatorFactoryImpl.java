package com.hotel.analysis.core.data;

import com.hotel.analysis.core.cache.window.DiffMaxSlidingWindow;
import com.hotel.analysis.core.cache.window.StatWindowFactory;
import com.hotel.analysis.core.condition.*;
import com.hotel.analysis.core.condition.base.AndCondition;
import com.hotel.analysis.core.condition.base.ICondition;
import com.hotel.analysis.core.condition.base.OrCondition;
import com.hotel.analysis.core.event.SpecialEventContext;
import com.hotel.analysis.core.event.SpecialEventRuleRegistry;
import com.hotel.analysis.core.model.ReportEventConfig;
import com.hotel.analysis.core.model.RoomConfig;
import com.hotel.analysis.core.rule.EventRule;
import com.hotel.analysis.core.rule.RoomRule;
import com.hotel.analysis.service.RawDataService;
import com.hotel.model.nxt.RawData;
import com.hotel.model.user.Device;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

public class TimedSensorDataAggregatorFactoryImpl implements TimedSensorDataAggregatorFactory {

    @Override
    public TimedSensorDataAggregator rebuildAggregator(SpecialEventContext context, SpecialEventRuleRegistry specialEventRuleRegistry, RawDataService rawDataService, StatWindowFactory statWindowFactory, HashMap<Integer, Device> devicesLocationMap, List<RoomConfig> roomConfigs, Date nowTime) {
        TimedSensorDataAggregator timedSensorDataAggregator = new TimedSensorDataAggregator();
        final int[] maxWindowsSize = {0}; //暂时所有type的最大窗口值，后期可以优化为每个type的最大值填充
        Set<String> devices = devicesLocationMap.values().stream().map(Device::getDeviceId).collect(Collectors.toSet());
        for (RoomConfig roomConfig : roomConfigs) {
            if (devices.contains(roomConfig.getRule().getDeviceId())) {
                RoomRule roomRule = roomConfig.getRule();
                if (roomRule.getConditions() != null && !roomRule.getConditions().isEmpty()) {
                    for (RoomCondition condition : roomRule.getConditions()) {
                        timedSensorDataAggregator.registerWindows(statWindowFactory, roomConfig.getDeviceId()
                                , condition.getSensorType()
                                , condition.getCompareType()
                                , condition, new HashMap<>());
                        if (maxWindowsSize[0] < condition.getOffset()) {
                            maxWindowsSize[0] = condition.getOffset();
                        }
                    }
                }
                if (roomConfig.getEventRules() != null && !roomConfig.getEventRules().isEmpty()) {
                    for (EventRule eventRule : roomConfig.getEventRules()) {
                        for (EventCondition eventCondition : eventRule.getEventConditions()) {
                            timedSensorDataAggregator.registerWindows(statWindowFactory, roomConfig.getDeviceId()
                                    , eventCondition.getSensorType()
                                    , eventCondition.getCompareType()
                                    , eventCondition, new HashMap<>());
                            if (maxWindowsSize[0] < eventCondition.getOffset()) {
                                maxWindowsSize[0] = eventCondition.getOffset();
                            }
                        }
                    }
                }
            }
        }
        if (specialEventRuleRegistry != null && !specialEventRuleRegistry.getNotifyRules().isEmpty()) {
            specialEventRuleRegistry.getNotifyRules().forEach(rule -> {
                maxWindowsSize[0] = registerWindowsForNotifyRule(timedSensorDataAggregator, statWindowFactory, devicesLocationMap, rule.getPreConditions(), maxWindowsSize[0]);
                maxWindowsSize[0] = registerWindowsForNotifyRule(timedSensorDataAggregator, statWindowFactory, devicesLocationMap, rule.getStartConditions(), maxWindowsSize[0]);
                maxWindowsSize[0] = registerWindowsForNotifyRule(timedSensorDataAggregator, statWindowFactory, devicesLocationMap, rule.getEndConditions(), maxWindowsSize[0]);
            });
        }
        addRawData(rawDataService, new ArrayList<>(devicesLocationMap.values()), nowTime, maxWindowsSize[0], timedSensorDataAggregator);
        return timedSensorDataAggregator;
    }

    @Override
    public TimedSensorDataAggregator rebuildAggregator(RawDataService rawDataService, StatWindowFactory statWindowFactory, Map<Integer, Device> groupDevices, ReportEventConfig reportEventConfigs, Date now) {
        TimedSensorDataAggregator timedSensorDataAggregator = new TimedSensorDataAggregator();
        final int[] maxWindowsSize = {0}; //暂时所有type的最大窗口值，后期可以优化为每个type的最大值填充
        if (reportEventConfigs != null) {
            reportEventConfigs.getReportEventRules().forEach((integer, reportEventRule) -> {
                maxWindowsSize[0] = registerWindowsForReportEventRule(timedSensorDataAggregator, statWindowFactory, groupDevices, reportEventRule.getStartCondition(), maxWindowsSize[0]);
                maxWindowsSize[0] = registerWindowsForReportEventRule(timedSensorDataAggregator, statWindowFactory, groupDevices, reportEventRule.getEndCondition(), maxWindowsSize[0]);
            });
        }
        addRawData(rawDataService, new ArrayList<>(groupDevices.values()), now, maxWindowsSize[0], timedSensorDataAggregator);
        return timedSensorDataAggregator;
    }

    private static void addRawData(RawDataService rawDataService, List<Device> groupDevices, Date now, int maxWindowsSize, TimedSensorDataAggregator timedSensorDataAggregator) {
        if (!timedSensorDataAggregator.getTypes().isEmpty() && maxWindowsSize > 0) {
            SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:00");
            Calendar preTime = Calendar.getInstance();
            preTime.setTime(now);
            preTime.add(Calendar.MINUTE, -maxWindowsSize);
            preTime.set(Calendar.SECOND, 0);
            List<RawData> rawData = rawDataService.getDeviceMaxValueForTime(groupDevices, formatter.format(preTime.getTime()), formatter.format(now));
            for (RawData data : rawData) {
                // 按分钟对齐
                long minuteTimestamp = (data.getTime().getTime() / 60000) * 60000;
                timedSensorDataAggregator.add(minuteTimestamp, data.getDeviceId(), data.getType(), data.getValue(), data.getLastValue());
            }
        }
    }

    private static int registerWindowsForReportEventRule(TimedSensorDataAggregator timedSensorDataAggregator
            , StatWindowFactory statWindowFactory, Map<Integer, Device> groupDevices
            , ICondition reportCondition, int maxWindowsSize) {
        if (reportCondition instanceof ReportEventCondition) {
            ReportEventCondition condition = (ReportEventCondition) reportCondition;
            Device device = groupDevices.get(condition.getLocationType());
            if (device != null) {
                HashMap<String, Object> options = new HashMap<>();
                if (condition.getCompareType()
                        == CompareType.DIFF_MAX && condition.getDiff() != null) {
                    options.put(DiffMaxSlidingWindow.LAG_MINUTES, condition.getDiff());
                }
                timedSensorDataAggregator.registerWindows(statWindowFactory, device.getDeviceId()
                        , condition.getSensorType()
                        , condition.getCompareType()
                        , condition, options);
                if (maxWindowsSize < condition.getOffset()) {
                    return condition.getOffset();
                }
            }
        } else if (reportCondition instanceof AndCondition) {
            AndCondition condition = (AndCondition) reportCondition;
            for (ICondition c : condition.getConditions()) {
                maxWindowsSize = registerWindowsForReportEventRule(timedSensorDataAggregator, statWindowFactory, groupDevices, c, maxWindowsSize);
            }
        } else if (reportCondition instanceof OrCondition) {
            OrCondition condition = (OrCondition) reportCondition;
            for (ICondition c : condition.getConditions()) {
                maxWindowsSize = registerWindowsForReportEventRule(timedSensorDataAggregator, statWindowFactory, groupDevices, c, maxWindowsSize);
            }
        }
        return maxWindowsSize;
    }

    private static int registerWindowsForNotifyRule(TimedSensorDataAggregator timedSensorDataAggregator
            , StatWindowFactory statWindowFactory, Map<Integer, Device> groupDevices
            , List<NotifyEventCondition> notifyEventCondition, int maxWindowsSize) {
        for (NotifyEventCondition condition : notifyEventCondition) {
            Device device = groupDevices.get(condition.getLocationType());
            if (device != null) {
                timedSensorDataAggregator.registerWindows(statWindowFactory, device.getDeviceId()
                        , condition.getSensorType()
                        , condition.getCompareType()
                        , condition, new HashMap<>());
                if (maxWindowsSize < condition.getOffset()) {
                    maxWindowsSize = condition.getOffset();
                }
            }
        }
        return maxWindowsSize;
    }

}