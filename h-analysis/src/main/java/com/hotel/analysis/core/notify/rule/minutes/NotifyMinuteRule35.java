package com.hotel.analysis.core.notify.rule.minutes;

import com.hotel.analysis.core.condition.CompareCondition;
import com.hotel.analysis.core.condition.CompareType;
import com.hotel.analysis.core.condition.NotifyEventCondition;
import com.hotel.analysis.core.notify.rule.BaseMinutesRule;
import com.hotel.model.nxt.RawDataType;
import com.hotel.model.user.analysis.RoomType;
import com.hotel.model.user.analysis.SpecialEventType;

public class NotifyMinuteRule35 extends BaseMinutesRule {

    @Override
    public int getNotifyType() {
        return 35;
    }

    @Override
    public int getLevel() {
        return 2;
    }

    NotifyMinuteRule35() {
        this(false);
    }

    NotifyMinuteRule35(boolean test) {
        super(35, 75);
        setTitle("提示");
        setContent("長者在家中已連續超過 30 分鐘沒有活動。請立即確認其安全狀況。");
        CompareCondition preCompareCondition = CompareCondition.parseCompareExpression(CompareType.OFFSET, "(20,)");
        getPreConditions().add(
                new NotifyEventCondition(RawDataType.MOTION
                        , RoomType.KITCHEN.getCode()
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
        private static final NotifyMinuteRule35 INSTANCE = new NotifyMinuteRule35();
        private static final NotifyMinuteRule35 INSTANCE2 = new NotifyMinuteRule35(true);
    }

    public static NotifyMinuteRule35 getInstance() {
        return NotifyMinuteRule35.Holder.INSTANCE;
    }

    public static NotifyMinuteRule35 getTestInstance() {
        return NotifyMinuteRule35.Holder.INSTANCE2;
    }

}
