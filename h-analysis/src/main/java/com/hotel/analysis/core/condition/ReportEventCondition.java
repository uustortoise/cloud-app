package com.hotel.analysis.core.condition;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.hotel.analysis.core.cache.window.EmptyWindow;
import com.hotel.analysis.core.cache.window.IWindow;
import com.hotel.analysis.core.cache.window.IWindowProvider;
import com.hotel.analysis.core.cache.window.StatWindowFactory;
import com.hotel.analysis.core.condition.base.ICondition;
import com.mysql.cj.util.StringUtils;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.Map;
import java.util.Objects;

/**
 * 事件条件：
 * - 支持 OFFSET / MAX / AVG / SUM / PERCENT
 * - 支持连续分钟数 (durationMinutes)
 * - 支持最近 N 分钟满足次数 (count)
 * - 支持触发后延续 N 分钟 (remindMatchMinutes)
 *
 * 幂等保障：
 * - 同一分钟内多次调用 match()，只在第一次调用时进行状态累加与更新；
 *   后续在同一分钟内的调用直接返回第一次的结果，不改动任何内部状态。
 */
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ReportEventCondition extends CompareCondition implements IWindowProvider, ICondition {

    private int sensorType;
    private int locationType;
    private IWindow window = EmptyWindow.INSTANCE;

    private int offset;
    private Integer diff;
    private Integer durationMinutes;       // 连续满足分钟数
    private Integer count;                 // 最近 N 分钟满足次数
    private Integer remindMatchMinutes;    // 触发后延续分钟数

    private Date lastMatchTime;            // 最近一次满足的时间
    private ConditionSatisfiedCounter counter;
    private TimeRangeCondition timeRangeCondition;

    // ==== 内部状态：用于逻辑时间同步 ====
    private Long lastEvaluatedMinute = null; // 上次真正“结算”的分钟（用于补齐缺口）
    private int consecutiveSatisfied = 0;    // 连续满足分钟数

    // ==== 同分钟幂等缓存 ====
    // 说明：记录“上一次 match 结算所在的分钟”以及“该分钟的最终结果”
    // 如果在同一分钟再次调用 match，则直接返回该结果，不做任何状态更新
    private Long lastComputedMinute = null;
    private Boolean lastComputedResult = null;

    public ReportEventCondition(int sensorType, int locationType, CompareType compareType, Operator operator,
                                float thresholdLow, float thresholdHigh,
                                int offset, Integer diff,
                                Integer durationMinutes, Integer count, Integer remindMatchMinutes,
                                TimeRangeCondition timeRangeCondition) {
        super(compareType, operator, thresholdLow, thresholdHigh);
        this.sensorType = sensorType;
        this.locationType = locationType;
        this.offset = offset;
        this.diff = diff;
        this.durationMinutes = durationMinutes;
        this.count = count;
        this.remindMatchMinutes = remindMatchMinutes;
        this.timeRangeCondition = timeRangeCondition;

        if (count != null && count > 0 && offset > 0) {
            this.counter = new ConditionSatisfiedCounter(offset);
        }
    }

    // ===== JSON 反序列化 =====
    @JsonCreator
    public static ReportEventCondition fromJson(
            @JsonProperty("type") int sensorType,
            @JsonProperty("location") int locationType,
            @JsonProperty("op") String compareType,
            @JsonProperty("range") String rangeExpr,
            @JsonProperty("offset") Integer offset,
            @JsonProperty("diff") Integer diff,
            @JsonProperty("duration") Integer durationMinutes,
            @JsonProperty("count") Integer count,
            @JsonProperty("remind") Integer remindMatchMinutes,
            @JsonProperty("time") String timeExpr
    ) {
        int safeOffset = offset != null ? offset : 0;
        CompareType ct = getCompareTypeFromString(compareType, CompareType.OFFSET);

        CompareCondition base = CompareCondition.parseCompareExpression(ct, rangeExpr);
        if (base == null) return null;

        TimeRangeCondition trc = null;
        if (!StringUtils.isNullOrEmpty(timeExpr)) {
            trc = TimeRangeCondition.parseCompareExpression(timeExpr, true);
        }

        return new ReportEventCondition(
                sensorType, locationType,
                base.compareType, base.operator,
                base.thresholdLow, base.thresholdHigh,
                safeOffset, diff,
                durationMinutes, count, remindMatchMinutes,
                trc
        );
    }

    // ===== IWindowProvider =====
    @Override
    public IWindow create(StatWindowFactory factory, Map<String, Object> options) {
        window = factory.createWindows(offset, compareType, options);
        return window;
    }

    @Override
    public void addWindowValue(long time, int sensorType, float value) {
        if (sensorType == this.sensorType) {
            window.add(time, value);
        }
    }

    @Override
    public int getWindowSize() {
        return offset;
    }

    // ===== 核心判断 =====
    @Override
    public boolean match(Date baseTime, Date time) {
        final long ts = time.getTime();
        final long curMinute = ts / 60000L;

        // === 幂等：同一分钟重复调用，直接返回缓存结果 ===
        if (Objects.equals(lastComputedMinute, curMinute) && lastComputedResult != null) {
            return lastComputedResult;
        }

        // 1) 时间范围判断（不在范围也缓存结果，保证同分钟内幂等）
        if (timeRangeCondition != null && !timeRangeCondition.matchTime(baseTime, time)) {
            syncGapWithFalse(curMinute);
            cacheMinuteResult(curMinute, false);
            return false;
        }

        // 2) 同步缺失分钟（把缺口全部按 false 补齐，并断开连续）
        syncGapWithFalse(curMinute);

        // 3) 判断当前分钟的基础条件
        boolean satisfiedNow = evaluateCurrentMinute(ts);

        // 4) 连续分钟统计（仅本分钟第一次调用才会走到这里）
        if (satisfiedNow) {
            consecutiveSatisfied++;
        } else {
            consecutiveSatisfied = 0;
        }
        boolean durationOk = (durationMinutes == null || durationMinutes <= 1 || consecutiveSatisfied >= durationMinutes);

        // 5) 最近 N 分钟满足次数（counter 仅在第一次调用时推进）
        if (counter != null) {
            counter.add(satisfiedNow);
            satisfiedNow = counter.isSatisfied(count);
        }

        // 6) 最终结果 = 当前分钟满足 + duration/count 校验
        boolean finalSatisfied = satisfiedNow && durationOk;

        // 7) 触发后延续（只在第一次调用时更新 lastMatchTime）
        if (finalSatisfied) {
            lastMatchTime = time;
        } else if (lastMatchTime != null && remindMatchMinutes != null && remindMatchMinutes > 0) {
            long diffMinutes = (ts - lastMatchTime.getTime()) / 60000;
            if (diffMinutes <= remindMatchMinutes) {
                finalSatisfied = true;
                // 注意：延续命中不更新 lastMatchTime，以免无限延长
            }
        }

        // 8) 该分钟已“结算”，更新 lastEvaluatedMinute
        lastEvaluatedMinute = curMinute;

        // 9) 缓存同分钟的最终结果，保证幂等
        cacheMinuteResult(curMinute, finalSatisfied);

        return finalSatisfied;
    }

    // ===== 辅助方法 =====

    /**
     * 同步缺失分钟：全部按不满足(false)处理，并直接断开连续
     */
    private void syncGapWithFalse(long curMinute) {
        if (lastEvaluatedMinute == null) {
            // 首次调用，设为当前分钟前一分钟，方便后续 gap 计算
            lastEvaluatedMinute = curMinute - 1;
            return;
        }
        long gap = curMinute - lastEvaluatedMinute - 1;
        if (gap <= 0) return;

        // 缺失分钟一律当成不满足
        consecutiveSatisfied = 0;
        if (counter != null) {
            for (long i = 0; i < gap; i++) {
                counter.add(false);
            }
        }

        lastEvaluatedMinute = curMinute - 1;
    }

    /**
     * 判断当前分钟是否满足
     */
    private boolean evaluateCurrentMinute(long ts) {
        double currentValue;
        if (compareType == CompareType.AVG_PERCENT) {
            double now = window.getPendingValue(ts).orElse(Double.NaN);
            double avg = window.getWindowValue(ts, true).orElse(Double.NaN);
            if (Double.isNaN(now) || Double.isNaN(avg) || avg == 0) {
                return false;
            }
            currentValue = now / avg;
        } else {
            currentValue = window.getWindowValue(ts, true).orElse(0f);
        }
        return !Float.isNaN(matches((float) currentValue));
    }

    /**
     * 缓存“本分钟”的最终结果，保证同一分钟内多次调用幂等
     */
    private void cacheMinuteResult(long curMinute, boolean result) {
        this.lastComputedMinute = curMinute;
        this.lastComputedResult = result;
    }
}