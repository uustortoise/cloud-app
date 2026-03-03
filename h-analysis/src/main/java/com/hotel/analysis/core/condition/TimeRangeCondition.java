package com.hotel.analysis.core.condition;

import lombok.Data;
import org.apache.http.util.TextUtils;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

@Data
public class TimeRangeCondition {

    public Operator operator;
    public Long low;   // 偏移毫秒数
    public Long high;  // 偏移毫秒数
    public AdjustBaseTimeListener listener;

    /**
     * 是否使用相对 baseTime 当前时刻作为基准
     * <p>
     * 默认: false （推荐）
     * - 所有偏移都从 baseTime 当天的 00:00:00 开始计算
     * - 例如 baseTime=2025-09-11 12:00:00
     * 表达式 [3:30,10:00] => 2025-09-11 03:30:00 ~ 2025-09-11 10:00:00
     * 表达式 [-1d+8:00,1d+10:00] => 2025-09-10 08:00:00 ~ 2025-09-12 10:00:00
     * <p>
     * true （相对模式）
     * - 偏移基于 baseTime 的时分秒
     * - 例如 baseTime=2025-09-11 12:00:00
     * 表达式 [-4h,2h] => 2025-09-11 08:00:00 ~ 2025-09-11 14:00:00
     */
    private boolean relativeMode = false;

    public TimeRangeCondition(Operator operator, long low, long high) {
        this.operator = operator;
        this.low = low;
        this.high = high;
    }

    /**
     * 判断指定时间是否满足该范围条件
     */
    public boolean matchTime(Date baseTime, Date time) {
        long baseMillis = getBaseMillis(baseTime);
        long targetMillis = time.getTime();

        switch (operator) {
            case GT:
                return targetMillis > baseMillis + low;
            case GE:
                return targetMillis >= baseMillis + low;
            case LT:
                return targetMillis < baseMillis + high;
            case LE:
                return targetMillis <= baseMillis + high;
            case RANGE_INCLUSIVE:
                return targetMillis >= baseMillis + low && targetMillis <= baseMillis + high;
            case RANGE_EXCLUSIVE:
                return targetMillis > baseMillis + low && targetMillis < baseMillis + high;
            case RANGE_EXCLUSIVE_START:
                return targetMillis > baseMillis + low && targetMillis <= baseMillis + high;
            case RANGE_EXCLUSIVE_END:
                return targetMillis >= baseMillis + low && targetMillis < baseMillis + high;
            default:
                return false;
        }
    }

    /**
     * 解析表达式
     * 支持写法:
     * [3:30,10:00]      → 当天 03:30~10:00
     * [-1d+8:00,1d+10:00] → 前一天 08:00 到 后一天 10:00
     * [,8:00]           → <= 当天 08:00
     * [8:,]             → >= 当天 08:00
     * [:30,8:]          → 00:30 ~ 08:00
     */
    public static TimeRangeCondition parseCompareExpression(String expr, boolean timeFormat) {
        if (TextUtils.isEmpty(expr)) return null;
        expr = expr.trim();

        // 区间表达式
        if ((expr.startsWith("[") || expr.startsWith("(")) &&
                (expr.endsWith("]") || expr.endsWith(")"))) {

            boolean includeLow = expr.startsWith("[");
            boolean includeHigh = expr.endsWith("]");

            String inner = expr.substring(1, expr.length() - 1).trim();
            String[] parts = inner.split(",", -1);
            if (parts.length != 2) return null;

            String left = parts[0].trim();
            String right = parts[1].trim();

            long low = Long.MIN_VALUE;
            long high = Long.MAX_VALUE;

            try {
                if (!left.isEmpty()) {
                    low = parseOffset(left, timeFormat);
                }
                if (!right.isEmpty()) {
                    high = parseOffset(right, timeFormat);
                }
            } catch (Exception e) {
                return null;
            }

            Operator op;
            if (low == Long.MIN_VALUE) {
                op = includeHigh ? Operator.LE : Operator.LT;
                return new TimeRangeCondition(op, 0, high);
            } else if (high == Long.MAX_VALUE) {
                op = includeLow ? Operator.GE : Operator.GT;
                return new TimeRangeCondition(op, low, 0);
            } else {
                if (includeLow && includeHigh) op = Operator.RANGE_INCLUSIVE;
                else if (!includeLow && !includeHigh) op = Operator.RANGE_EXCLUSIVE;
                else if (!includeLow) op = Operator.RANGE_EXCLUSIVE_START;
                else op = Operator.RANGE_EXCLUSIVE_END;
                return new TimeRangeCondition(op, low, high);
            }
        }

        // 单点日内时间: 3:30
        if (expr.matches("\\d{1,2}:\\d{2}(:\\d{2})?")) {
            long t = parseDayTimeToMillis(expr);
            return new TimeRangeCondition(Operator.RANGE_INCLUSIVE, t, t);
        }

        return null;
    }

    private static long parseOffset(String str, boolean timeFormat) {
        if (!timeFormat) {
            return Long.parseLong(str);
        }
        // 补全简写
        if (str.startsWith(":")) { // :30 → 0:30
            str = "0" + str;
        }
        if (str.endsWith(":")) { // 8: → 8:00
            str = str + "00";
        }
        return parseTimeOffsetToMilliseconds(str);
    }

    private Date adjustBaseTime(Date baseTime) {
        if (listener == null) return baseTime;
        return listener.adjustBaseTime(baseTime);
    }

    /**
     * 基准毫秒数，考虑 relativeMode
     */
    private long getBaseMillis(Date baseTime) {
        if (relativeMode) {
            return adjustBaseTime(baseTime).getTime();
        } else {
            Calendar cal = Calendar.getInstance();
            cal.setTime(adjustBaseTime(baseTime));
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            return cal.getTimeInMillis();
        }
    }

    /**
     * 支持 -1d+8:00 写法
     */
    private static long parseTimeOffsetToMilliseconds(String timeStr) {
        boolean negative = timeStr.startsWith("-");
        if (negative) timeStr = timeStr.substring(1);

        long days = 0;
        if (timeStr.contains("d")) {
            String[] parts = timeStr.split("d", 2);
            days = Long.parseLong(parts[0]);
            timeStr = parts.length > 1 ? parts[1] : "";
        }

        long baseMillis = days * 86400_000L;
        if (timeStr.startsWith("+")) timeStr = timeStr.substring(1);

        if (!timeStr.isEmpty()) {
            baseMillis += parseDayTimeToMillis(timeStr);
        }

        return negative ? -baseMillis : baseMillis;
    }

    /**
     * 3:30 → 当日毫秒偏移
     */
    private static long parseDayTimeToMillis(String timeStr) {
        String[] parts = timeStr.split(":");
        int hour = Integer.parseInt(parts[0]);
        int minute = parts.length > 1 ? Integer.parseInt(parts[1]) : 0;
        int second = parts.length > 2 ? Integer.parseInt(parts[2]) : 0;
        return (hour * 3600L + minute * 60L + second) * 1000L;
    }

    public interface AdjustBaseTimeListener {
        Date adjustBaseTime(Date baseTime);
    }

    private String formatMillis(long millis) {
        long totalSec = Math.abs(millis) / 1000;
        long sign = millis < 0 ? -1 : 1;
        long d = totalSec / 86400;
        long h = (totalSec % 86400) / 3600;
        long m = (totalSec % 3600) / 60;
        long s = totalSec % 60;
        String str = (d > 0 ? d + "d" : "") + (h > 0 ? h + "h" : "") +
                (m > 0 ? m + "m" : "") + (s > 0 ? s + "s" : "");
        return (sign < 0 ? "-" : "") + (str.isEmpty() ? "0s" : str);
    }

    @Override
    public String toString() {
        switch (operator) {
            case GT:
                return "> " + formatMillis(low);
            case GE:
                return ">= " + formatMillis(low);
            case LT:
                return "< " + formatMillis(high);
            case LE:
                return "<= " + formatMillis(high);
            case RANGE_INCLUSIVE:
                return "[" + formatMillis(low) + "," + formatMillis(high) + "]";
            case RANGE_EXCLUSIVE:
                return "(" + formatMillis(low) + "," + formatMillis(high) + ")";
            case RANGE_EXCLUSIVE_START:
                return "(" + formatMillis(low) + "," + formatMillis(high) + "]";
            case RANGE_EXCLUSIVE_END:
                return "[" + formatMillis(low) + "," + formatMillis(high) + ")";
            default:
                return "unknown";
        }
    }

    /**
     * 格式化为绝对时间区间
     */
    public String formatRange(Date baseTime) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        long baseMillis = getBaseMillis(baseTime);

        String lowStr = low == Long.MIN_VALUE ? "-INF" : sdf.format(new Date(baseMillis + low));
        String highStr = high == Long.MAX_VALUE ? "+INF" : sdf.format(new Date(baseMillis + high));
        return "[" + lowStr + " ~ " + highStr + "]";
    }

}