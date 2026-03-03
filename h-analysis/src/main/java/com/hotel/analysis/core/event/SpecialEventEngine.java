package com.hotel.analysis.core.event;

import com.hotel.analysis.core.cache.EventDataWindows;
import com.hotel.model.user.GroupEventStatus;
import com.hotel.model.user.NotificationLog;
import com.hotel.model.user.UserInfo;

import java.util.Date;
import java.util.List;

public class SpecialEventEngine {

    /**
     * 事件触发、结束判断核心逻辑
     */
    private final SpecialEventEvaluator evaluator;
    /**
     * 事件触发后处理（通知、落库）
     */
    private final EventDispatcher dispatcher;

    public SpecialEventEngine(SpecialEventEvaluator evaluator
            , EventDispatcher dispatcher) {
        this.evaluator = evaluator;
        this.dispatcher = dispatcher;
    }

    /**
     * 执行一次周期判断任务（如每15分钟调用）
     *
     * @param context    需要处理的事件上下文
     * @param time       当前时间
     * @param recentData 最近缓存的分钟的传感器数据（按时间升序）
     */
    public void evaluateGroupEvents(SpecialEventContext context, Date time, EventDataWindows recentData) {
        List<GroupEventStatus> candidates = evaluator.evaluateCandidates(context, time, recentData);
        dispatcher.dispatchEvent(context, candidates, time);
    }

    /**
     * 执行一次周期判断任务
     *
     * @param context 需要处理的事件上下文
     * @param time    当前时间
     */
    public void evaluateGroupNotify(SpecialEventContext context, List<UserInfo> userInfos, Date time) {
        List<NotificationLog> notificationLogs = evaluator.evaluateNotify(context, userInfos, time);
        dispatcher.dispatchNotify(context, notificationLogs, time);
    }

}
