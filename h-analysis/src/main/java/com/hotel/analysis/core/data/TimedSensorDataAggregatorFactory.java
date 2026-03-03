package com.hotel.analysis.core.data;

import com.hotel.analysis.core.cache.window.StatWindowFactory;
import com.hotel.analysis.core.event.SpecialEventContext;
import com.hotel.analysis.core.event.SpecialEventRuleRegistry;
import com.hotel.analysis.core.model.ReportEventConfig;
import com.hotel.analysis.core.model.RoomConfig;
import com.hotel.analysis.service.RawDataService;
import com.hotel.model.user.Device;
import com.hotel.model.user.GroupConfig;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

interface TimedSensorDataAggregatorFactory {
    TimedSensorDataAggregator rebuildAggregator(SpecialEventContext context, SpecialEventRuleRegistry specialEventRuleRegistry, RawDataService rawDataService, StatWindowFactory statWindowFactory, HashMap<Integer, Device> devicesLocationMap, List<RoomConfig> roomConfigs, Date now);

    TimedSensorDataAggregator rebuildAggregator(RawDataService rawDataService, StatWindowFactory statWindowFactory, Map<Integer, Device> groupDevices, ReportEventConfig reportEventConfigs, Date now);
}
