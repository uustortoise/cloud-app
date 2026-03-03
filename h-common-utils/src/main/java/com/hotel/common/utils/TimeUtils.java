package com.hotel.common.utils;

import java.time.Instant;
import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;

public class TimeUtils {

    public static Date getDateByDayStartOffset(int offset) {
        return getDateByDayStartOffset(Calendar.getInstance().getTime(), offset);
    }

    public static boolean isGreaterThanOrEqual(Date date1, Date date2) {
        return date1.equals(date2) || date1.after(date2);  // 如果 date1 等于或在 date2 之后，返回 true
    }

    public static boolean isLessThanOrEqual(Date date1, Date date2) {
        return date1.equals(date2) || date1.before(date2);  // 如果 date1 等于或在 date2 之前，返回 true
    }

    public static int getMinutesOfDay(Date date) {
        if (date == null) {
            return 0;  // 返回0或者处理null的情况
        }

        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);

        // 获取当前时间的小时和分钟
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        // 计算从当天00:00到该时间点的分钟数
        return hour * 60 + minute;
    }

    public static Calendar toDateOnlyCalendar(Date date) {
        if (date == null) {
            return null;
        }
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        clearTime(cal);
        return cal;
    }

    public static Integer compareDate(Date date1, Date date2) {
        if (date1 == null || date2 == null) {
            return null;
        }
        Calendar cal1 = toDateOnlyCalendar(date1);
        Calendar cal2 = toDateOnlyCalendar(date2);
        return cal1.compareTo(cal2);
    }

    public static boolean isDateEqual(Date date1, Date date2) {
        Integer cmp = compareDate(date1, date2);
        return cmp != null && cmp == 0;
    }

    public static boolean isDateBefore(Date date1, Date date2) {
        Integer cmp = compareDate(date1, date2);
        return cmp != null && cmp < 0;
    }

    public static boolean isDateBeforeOrEqual(Date date1, Date date2) {
        Integer cmp = compareDate(date1, date2);
        return cmp != null && cmp <= 0;
    }

    /**
     * 获取前offset天的0起始位置
     *
     * @param date
     * @param offset
     * @return
     */
    public static Date getDateByDayStartOffset(Date date, int offset) {
        Calendar c = Calendar.getInstance();
        c.setTime(date);
        clearTime(c);
        c.add(Calendar.DAY_OF_MONTH, offset);
        return c.getTime();
    }

    public static Date getTimeBeforeMinutes(Date date, int offsetMinutes) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.MINUTE, -offsetMinutes);  // 向前偏移指定分钟数
        return calendar.getTime();  // 返回偏移后的时间
    }

    public static void clearTimeSaveHour(Calendar calendar) {
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
    }

    // 清除时间部分，只保留年月日
    public static void clearTime(Calendar calendar) {
        clearTimeSaveHour(calendar);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
    }

    public static Date truncateToDay(Date date) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        setToDayStart(cal);
        return cal.getTime();
    }

    public static Integer calculateAge(String timestampStr) {
        try {
            if (timestampStr == null || timestampStr.isEmpty()) {
                return null;
            }
            long timestamp = Long.parseLong(timestampStr); // 转成 long
            LocalDate birthday = Instant.ofEpochMilli(timestamp)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate();

            LocalDate today = LocalDate.now();
            return Period.between(birthday, today).getYears();

        } catch (Exception e) {
            return null;
        }
    }

    public static boolean isSameMinute(Date d1, Date d2) {
        if (d1 == null || d2 == null) return false;
        return d1.getTime() / 60_000L == d2.getTime() / 60_000L;
    }

    public static boolean isDiffOneMinute(Date d1, Date d2) {
        Calendar c1 = Calendar.getInstance();
        c1.setTime(d1);
        c1.set(Calendar.SECOND, 0);
        c1.set(Calendar.MILLISECOND, 0);

        Calendar c2 = Calendar.getInstance();
        c2.setTime(d2);
        c2.set(Calendar.SECOND, 0);
        c2.set(Calendar.MILLISECOND, 0);

        long diff = Math.abs(c1.getTimeInMillis() - c2.getTimeInMillis());
        return diff == 60_000; // 一分钟的毫秒数
    }

    public static boolean durationGreaterOrEqual(Date start, Date end, int minutes) {
        return (end.getTime() - start.getTime()) >= minutes * 60_000L;
    }

    public static boolean inMainSleepTime(Date baseDate, Date startDate) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(baseDate);
        cal.set(Calendar.HOUR_OF_DAY, 20);
        clearTimeSaveHour(cal);
        Date startSleep = cal.getTime();

        cal.add(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.HOUR_OF_DAY, 10);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        Date endSleep = cal.getTime();
        return !startDate.before(startSleep) && !startDate.after(endSleep);
    }

    public static boolean isAfterNextDayHour(Date baseDate, Date startDate, int hour) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(baseDate);
        cal.add(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.HOUR_OF_DAY, hour);
        clearTimeSaveHour(cal);
        Date nextDay = cal.getTime();
        return !startDate.before(nextDay);
    }

    public static boolean hasMinutesWithinPeriod(Date start, Date end,
                                                 int startHour, int startMinute,
                                                 int endHour, int endMinute, long duration) {
        Calendar cal = Calendar.getInstance();

        cal.set(Calendar.HOUR_OF_DAY, startHour);
        cal.set(Calendar.MINUTE, startMinute);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long periodStart = cal.getTimeInMillis();

        cal.set(Calendar.HOUR_OF_DAY, endHour);
        cal.set(Calendar.MINUTE, endMinute);
        long periodEnd = cal.getTimeInMillis();

        long s = start.getTime();
        long e = end.getTime();

        long overlapStart = Math.max(s, periodStart);
        long overlapEnd = Math.min(e, periodEnd);

        return overlapEnd - overlapStart >= duration * 60 * 1000;
    }

    public static int between(Date start, Date end) {
        if (start == null || end == null) {
            return 0;
        }
        long startMillis = truncateToDay(start).getTime();
        long endMillis = truncateToDay(end).getTime();

        if (endMillis < startMillis) {
            return 0;
        }
        return (int) ((endMillis - startMillis) / (24L * 60 * 60 * 1000));
    }

    public static Date alignWeekStart(Date date) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        setToDayStart(cal);
        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
        return cal.getTime();
    }

    public static Date alignWeekEnd(Date date) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        setToDayStart(cal);
        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
        cal.add(Calendar.DAY_OF_WEEK, 6);
        setToDayEnd(cal);
        return cal.getTime();
    }

    public static Date alignMonthStart(Date date) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        setToDayStart(cal);
        cal.set(Calendar.DAY_OF_MONTH, 1);
        return cal.getTime();
    }

    public static Date alignMonthEnd(Date date) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        setToDayStart(cal);
        cal.set(Calendar.DAY_OF_MONTH, 1);
        cal.add(Calendar.MONTH, 1);
        cal.add(Calendar.MILLISECOND, -1);
        return cal.getTime();
    }

    public static void setToDayStart(Calendar cal) {
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
    }

    public static Date setToDayStart(Date date) {
        return truncateToDay(date);
    }

    public static void setToDayEnd(Calendar cal) {
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
    }

    public static Date setToDayEnd(Date date) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        setToDayEnd(cal);
        return cal.getTime();
    }

    public static Date addDays(Date date, int days) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.DAY_OF_YEAR, days);
        return cal.getTime();
    }

    public static Date addMonths(Date date, int months) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.MONTH, months);
        return cal.getTime();
    }

    public static String toDayKey(Date date) {
        Calendar c = Calendar.getInstance();
        c.setTime(date);
        return c.get(Calendar.YEAR) + "-" +
                (c.get(Calendar.MONTH) + 1) + "-" +
                c.get(Calendar.DAY_OF_MONTH);
    }

}
