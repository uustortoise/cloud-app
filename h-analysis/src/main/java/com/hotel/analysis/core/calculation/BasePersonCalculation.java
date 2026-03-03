package com.hotel.analysis.core.calculation;

import com.hotel.model.user.GroupEvent;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public abstract class BasePersonCalculation {

    private int age;
    private float roomArea;


    /**
     * 获取洗手间使用指数
     *
     * @return
     */
    public abstract int getIToilet(int toiletCount, int sleepToiletCount);

    /**
     * 获取活动指数
     *
     * @return
     */
    public int getIMotion(int inHomeCount, int motionInHomeCount, int outTime) {
        int total = (int) (motionInHomeCount + outTime * 0.4f);
        int score;
        if (total <= 192) {
            // 0 ~ 192 -> 0 ~ 25
            score = linear(total, 0, 192, 0, 25);
        } else if (total <= 341) {
            // 193 ~ 341 -> 26 ~ 50
            score = linear(total, 193, 341, 26, 50);
        } else if (total <= 373) {
            // 342 ~ 373 -> 51 ~ 70
            score = linear(total, 342, 373, 51, 70);
        } else if (total <= 423) {
            // 374 ~ 423 -> 71 ~ 85
            score = linear(total, 374, 423, 71, 85);
        } else if (total < 565) {
            // 424 ~ 565 -> 86 ~ 100
            score = linear(total, 424, 565, 86, 100);
        } else {
            // ≥565 直接满分
            score = 100;
        }
        return clamp(score);
    }

    /**
     * 获取睡眠指数
     *
     * @param sleepTime
     * @param sleepQuality
     * @return
     */
    public abstract int getISleep(int sleepTime, int sleepQuality);

    /**
     * 计算实例
     *
     * @param goOutCount
     * @param sleepHour
     * @param motionIndex
     * @param lightIndex
     * @return
     */
    public abstract int getVisionScore(int goOutCount, float sleepHour, int motionIndex, int lightIndex);

    /**
     * 计算活动
     *
     * @param goOutCount
     * @param motionIndex
     * @param homeTime
     * @return
     */
    public abstract int getActiveScore(int goOutCount, int motionIndex, float homeTime);

    /**
     * 计算听力
     *
     * @param goOutEvents
     * @param hearingScore
     * @param sleepHour
     * @return
     */
    public abstract int getHearingScore(List<GroupEvent> goOutEvents, int hearingScore, float sleepHour);

    /**
     * 计算认知
     *
     * @param goOutCount
     * @param toiletCount
     * @param kitchenMaxDuration
     * @param sleepHour
     * @return
     */
    public abstract int getCognitionScore(int goOutCount, int toiletCount, int kitchenMaxDuration, float sleepHour);

    /**
     * 计算心理
     *
     * @param goOutCount
     * @param sleepHour
     * @param motionIndex
     * @return
     */
    public abstract int getPsychologyScore(int goOutCount, float sleepHour, int motionIndex);

    /**
     * 计算营养
     *
     * @param toiletLongDurationCount
     * @param sleepHour
     * @param toiletCount
     * @return
     */
    public abstract int getNutritionScore(int toiletLongDurationCount, float sleepHour, int toiletCount);

    /**
     * 线性插值计算，用于将一个区间内的值按比例映射到另一个区间。
     *
     * @param x  当前输入值（如睡眠分钟数）
     * @param x1 源区间起点（最小值）
     * @param x2 源区间终点（最大值）
     * @param y1 目标区间起点（对应 {@code x1} 的输出值）
     * @param y2 目标区间起点（对应 {@code x2} 的输出值）
     * @return 返回按比例计算后的整数评分结果会被限制在 {@code 0 ~ 100} 范围内
     */
    protected final int linear(int x, int x1, int x2, int y1, int y2) {
        double ratio = (double) (x - x1) / (x2 - x1);
        int value = (int) Math.round(y1 + ratio * (y2 - y1));
        return Math.max(0, Math.min(100, value));
    }

    /**
     * 限制在{@code 0 ~ 100} 范围内
     *
     * @param v 分数
     * @return 限制在 {@code 0 ~ 100} 范围内分数
     */
    protected int clamp(int v) {
        return Math.max(0, Math.min(100, v));
    }

}
