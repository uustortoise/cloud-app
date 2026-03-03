package com.hotel.analysis.core.condition;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class CompareCondition {

    protected CompareType compareType;
    protected Operator operator;
    protected float thresholdLow;
    protected float thresholdHigh;

    public CompareCondition(CompareType compareType, Operator operator, float thresholdLow, float thresholdHigh) {
        this.compareType = compareType;
        this.operator = operator;
        this.thresholdLow = thresholdLow;
        this.thresholdHigh = thresholdHigh;
    }

    public static CompareType getCompareTypeFromString(String compareType, CompareType defaultValue) {
        CompareType safeCompare = defaultValue;
        if (StringUtils.isNotBlank(compareType)) {
            switch (compareType.trim().toLowerCase()) {
                case "current":
                    safeCompare = CompareType.OFFSET;
                    break;
                case "avg":
                    safeCompare = CompareType.AVG;
                    break;
                case "max":
                    safeCompare = CompareType.MAX;
                    break;
                case "diff-max":
                    safeCompare = CompareType.DIFF_MAX;
                    break;
                case "avg-percent":
                    safeCompare = CompareType.AVG_PERCENT;
                    break;
            }
        }
        return safeCompare;
    }

    public static CompareCondition parseCompareExpression(CompareType compareType, String rangeExpr) {
        if (rangeExpr == null) return null;

        rangeExpr = rangeExpr.trim();

        if (rangeExpr.length() < 3 ||
                !(rangeExpr.startsWith("[") || rangeExpr.startsWith("(")) ||
                !(rangeExpr.endsWith("]") || rangeExpr.endsWith(")"))) {
            return null;
        }

        boolean includeLow = rangeExpr.startsWith("[");
        boolean includeHigh = rangeExpr.endsWith("]");

        String inner = rangeExpr.substring(1, rangeExpr.length() - 1).trim();
        String[] parts = inner.split(",", -1);

        if (parts.length != 2) return null;

        String left = parts[0].trim();
        String right = parts[1].trim();

        float low = Float.NEGATIVE_INFINITY;
        float high = Float.POSITIVE_INFINITY;

        if (!left.isEmpty()) {
            try {
                low = Float.parseFloat(left);
            } catch (NumberFormatException e) {
                return null;
            }
        }

        if (!right.isEmpty()) {
            try {
                high = Float.parseFloat(right);
            } catch (NumberFormatException e) {
                return null;
            }
        }

        // 推导操作符
        Operator op;
        if (Float.isInfinite(low)) {
            op = includeHigh ? Operator.LE : Operator.LT;
            return new CompareCondition(compareType, op, 0, high);
        } else if (Float.isInfinite(high)) {
            op = includeLow ? Operator.GE : Operator.GT;
            return new CompareCondition(compareType, op, low, 0);
        } else {
            if (includeLow && includeHigh) op = Operator.RANGE_INCLUSIVE;
            else if (!includeLow && !includeHigh) op = Operator.RANGE_EXCLUSIVE;
            else if (!includeLow) op = Operator.RANGE_EXCLUSIVE_START;
            else op = Operator.RANGE_EXCLUSIVE_END;
            return new CompareCondition(compareType, op, low, high);
        }
    }

    /**
     * 给定一个 value，计算其在 [thresholdLow, thresholdHigh) 区间内的值。
     */
    public float matches(float value) {
        switch (operator) {
            case GT:
                return value > thresholdLow ? value : Float.NaN;
            case GE:
                return value >= thresholdLow ? value : Float.NaN;
            case LT:
                return value < thresholdHigh ? value : Float.NaN;
            case LE:
                return value <= thresholdHigh ? value : Float.NaN;
            case RANGE_INCLUSIVE:
                if (value >= thresholdLow && value <= thresholdHigh) {
                    return value;
                } else {
                    return Float.NaN;
                }
            case RANGE_EXCLUSIVE:
                if (value > thresholdLow && value < thresholdHigh) {
                    return value;
                } else {
                    return Float.NaN;
                }
            case RANGE_EXCLUSIVE_START:
                if (value >= thresholdLow && value < thresholdHigh) {
                    return value;
                } else {
                    return Float.NaN;
                }
            case RANGE_EXCLUSIVE_END:
                if (value > thresholdLow && value <= thresholdHigh) {
                    return value;
                } else {
                    return Float.NaN;
                }
            default:
                return Float.NaN;
        }
    }

}
