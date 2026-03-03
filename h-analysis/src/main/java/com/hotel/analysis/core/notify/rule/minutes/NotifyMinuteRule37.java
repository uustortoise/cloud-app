package com.hotel.analysis.core.notify.rule.minutes;

import com.hotel.analysis.core.condition.CompareCondition;
import com.hotel.analysis.core.condition.CompareType;
import com.hotel.analysis.core.condition.NotifyEventCondition;
import com.hotel.analysis.core.notify.rule.BaseMinutesRule;
import com.hotel.model.nxt.RawDataType;
import com.hotel.model.user.analysis.RoomType;
import com.hotel.model.user.analysis.SpecialEventType;

public class NotifyMinuteRule37 extends BaseMinutesRule {

    @Override
    public int getNotifyType() {
        return 37;
    }

    @Override
    public int getLevel() {
        return 2;
    }

    NotifyMinuteRule37() {
        this(false);
    }

    NotifyMinuteRule37(boolean test) {
        super(37, 30);
        setTitle("提示");
        setContent("長者在家中已連續超過 30 分鐘沒有活動。請立即確認其安全狀況。");
        CompareCondition preCompareCondition = CompareCondition.parseCompareExpression(CompareType.OFFSET, "(20,)");
        getPreConditions().add(
                new NotifyEventCondition(RawDataType.MOTION
                        , RoomType.BATHROOM.getCode()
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
        private static final NotifyMinuteRule37 INSTANCE = new NotifyMinuteRule37();
        private static final NotifyMinuteRule37 INSTANCE2 = new NotifyMinuteRule37(true);
    }

    public static NotifyMinuteRule37 getInstance() {
        return NotifyMinuteRule37.Holder.INSTANCE;
    }

    public static NotifyMinuteRule37 getTestInstance() {
        return NotifyMinuteRule37.Holder.INSTANCE2;
    }

}
