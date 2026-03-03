package com.hotel.analysis.core.notify.rule.minutes;

import com.hotel.analysis.core.condition.CompareCondition;
import com.hotel.analysis.core.condition.CompareType;
import com.hotel.analysis.core.condition.NotifyEventCondition;
import com.hotel.analysis.core.notify.rule.BaseMinutesRule;
import com.hotel.model.nxt.RawDataType;
import com.hotel.model.user.analysis.RoomType;
import com.hotel.model.user.analysis.SpecialEventType;

public class NotifyMinuteRule36 extends BaseMinutesRule {

    @Override
    public int getNotifyType() {
        return 36;
    }

    @Override
    public int getLevel() {
        return 2;
    }

    NotifyMinuteRule36() {
        this(false);
    }

    NotifyMinuteRule36(boolean test) {
        super(36, 30);
        setTitle("提示");
        setContent("長者在家中已連續超過 30 分鐘沒有活動。請立即確認其安全狀況。");
        CompareCondition preCompareCondition = CompareCondition.parseCompareExpression(CompareType.OFFSET, "(20,)");
        getPreConditions().add(
                new NotifyEventCondition(RawDataType.MOTION
                        , RoomType.LIVING_ROOM.getCode()
                        , preCompareCondition.getCompareType()
                        , preCompareCondition.getOperator()
                        , preCompareCondition.getThresholdLow()
                        , preCompareCondition.getThresholdHigh()
                        , 0)
        );
        CompareCondition startCondition = CompareCondition.parseCompareExpression(CompareType.OFFSET, test ? "(,50)" : "(,3)");
        getStartCondition().add(
                new NotifyEventCondition(RawDataType.MOTION
                        , RoomType.LIVING_ROOM.getCode()
                        , startCondition.getCompareType()
                        , startCondition.getOperator()
                        , startCondition.getThresholdLow()
                        , startCondition.getThresholdHigh()
                        , 0)
        );
        getStartCondition().add(
                new NotifyEventCondition(RawDataType.MOTION
                        , RoomType.BEDROOM.getCode()
                        , startCondition.getCompareType()
                        , startCondition.getOperator()
                        , startCondition.getThresholdLow()
                        , startCondition.getThresholdHigh()
                        , 0)
        );
        getStartCondition().add(
                new NotifyEventCondition(RawDataType.MOTION
                        , RoomType.KITCHEN.getCode()
                        , startCondition.getCompareType()
                        , startCondition.getOperator()
                        , startCondition.getThresholdLow()
                        , startCondition.getThresholdHigh()
                        , 0)
        );
        getStartCondition().add(
                new NotifyEventCondition(RawDataType.MOTION
                        , RoomType.BATHROOM.getCode()
                        , startCondition.getCompareType()
                        , startCondition.getOperator()
                        , startCondition.getThresholdLow()
                        , startCondition.getThresholdHigh()
                        , 0)
        );
        getNotEventType().add(SpecialEventType.GO_OUT.getCode());
    }

    private static class Holder {
        private static final NotifyMinuteRule36 INSTANCE = new NotifyMinuteRule36();
        private static final NotifyMinuteRule36 INSTANCE2 = new NotifyMinuteRule36(true);
    }

    public static NotifyMinuteRule36 getInstance() {
        return Holder.INSTANCE;
    }

    public static NotifyMinuteRule36 getTestInstance() {
        return Holder.INSTANCE2;
    }

}
