package com.hotel.analysis.core.condition.base;

import lombok.Getter;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 复合条件公共基类：
 * - 支持“持续满足分钟数（durationMinutes）”
 * - 支持“同一分钟幂等”（同一分钟多次调用不重复推进内部状态）
 * - 支持“缺口同步”：跨分钟缺口一律按 false 处理 -> 断开连续
 *
 * 说明：
 * 1) 子类实现 evaluateMinute(...)，计算“当前分钟”的原生布尔值（不含持续分钟判定）。
 *    子类实现时应“不要短路”，要让所有子条件都执行 match()，以推进子条件的内部状态。
 * 2) 本基类只对“复合条件自身的连续分钟统计”负责；子条件的连续/计数由子条件自己维护。
 */
public abstract class CompositeConditionBase implements ICondition {

    @Getter
    protected final List<ICondition> conditions;

    /** 持续满足分钟数；null 或 <=1 表示不启用 */
    protected final Integer durationMinutes;

    /** 上次推进状态（结算）的分钟，用于计算缺口 */
    protected Long lastEvaluatedMinute = null;

    /** 复合结果（AND/OR）的连续为 true 的分钟计数 */
    protected int consecutiveSatisfied = 0;

    /** 同一分钟幂等缓存 */
    protected Long lastComputedMinute = null;
    protected Boolean lastComputedResult = null;

    protected CompositeConditionBase(List<ICondition> conditions, Integer durationMinutes) {
        this.conditions = conditions;
        this.durationMinutes = durationMinutes;
    }

    @Override
    public final boolean match(Date baseTime, Date time) {
        final long ts = time.getTime();
        final long curMinute = ts / 60000L;

        // 0) 幂等：同一分钟内直接返回缓存
        if (Objects.equals(lastComputedMinute, curMinute) && lastComputedResult != null) {
            return lastComputedResult;
        }

        // 1) 缺口同步：缺失分钟一律按 false，断开连续
        syncGapWithFalse(curMinute);

        // 2) 评估“当前分钟”的原生布尔值（子类实现，注意不短路）
        boolean now = evaluateMinute(baseTime, time);

        // 3) 连续分钟统计
        if (now) {
            consecutiveSatisfied++;
        } else {
            consecutiveSatisfied = 0;
        }

        // 4) 持续分钟判定
        boolean durationOk = (durationMinutes == null || durationMinutes <= 1 || consecutiveSatisfied >= durationMinutes);
        boolean finalResult = now && durationOk;

        // 5) 更新“已评估分钟”并缓存当分钟结果（保证幂等）
        lastEvaluatedMinute = curMinute;
        lastComputedMinute = curMinute;
        lastComputedResult = finalResult;

        return finalResult;
    }

    /**
     * 子类实现：计算“当前分钟”的原生布尔值（不含持续分钟数判定）
     * 要求：不得短路，需让所有子条件都执行 match() 以推进它们的内部状态。
     */
    protected abstract boolean evaluateMinute(Date baseTime, Date time);

    /**
     * 缺口同步：把缺失分钟都当作 false -> 断开连续
     */
    protected void syncGapWithFalse(long curMinute) {
        if (lastEvaluatedMinute == null) {
            // 首次：设置为当前分钟前一分钟，便于后续 gap 计算
            lastEvaluatedMinute = curMinute - 1;
            return;
        }
        long gap = curMinute - lastEvaluatedMinute - 1;
        if (gap <= 0) return;

        // 缺口视为 false，直接断开连续
        consecutiveSatisfied = 0;

        // 推进到当前分钟前一分钟
        lastEvaluatedMinute = curMinute - 1;
    }
}