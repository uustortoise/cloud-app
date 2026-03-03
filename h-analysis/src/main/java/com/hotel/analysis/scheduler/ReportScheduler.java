package com.hotel.analysis.scheduler;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hotel.analysis.core.calculation.BasePersonCalculation;
import com.hotel.analysis.core.calculation.PersonCalculationFactory;
import com.hotel.analysis.service.*;
import com.hotel.common.constants.MQConstants;
import com.hotel.common.utils.TimeUtils;
import com.hotel.model.user.*;
import com.hotel.model.user.analysis.RoomType;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Component
@Slf4j
public class ReportScheduler {

    private static final ThreadLocal<java.text.SimpleDateFormat> DATE_FMT =
            ThreadLocal.withInitial(() -> new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));
    private static final String WEEK_LOCK_KEY = "lock:report:weekly";
    private static final String MONTH_LOCK_KEY = "lock:report:monthly";

    @Autowired
    private TaskScheduler taskScheduler;
    @Autowired(required = false)
    private RedissonClient redisson;
    @Autowired
    private AmqpTemplate amqpTemplate;
    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    DeviceGroupService deviceGroupService;
    @Autowired
    UserDeviceGroupService userDeviceGroupService;
    @Autowired
    UserInfoService userInfoService;
    @Autowired
    SurveyAnswerService surveyAnswerService;
    @Autowired
    GroupMonthlyReportService groupMonthlyReportService;
    @Autowired
    GroupWeeklyReportService groupWeeklyReportService;
    @Autowired
    GroupDayReportService groupDayReportService;
    @Autowired
    PersonCalculationFactory personCalculationFactory;

    @PostConstruct
    public void init() {
        try {
//            Date startTime = formatter.parse("2026-01-12 00:00:00");
//            Date endTime = formatter.parse("2026-01-13 13:00:00");
//            runPeriodAnalysisByDevice(null, null, false);
//            Date startTime = null;
//            taskScheduler.schedule(() -> {
//                try {
//                    runPeriodAnalysisByDevice(null, null, true);
//                    runPeriodAnalysisByDevice(null, null, false);
//                } catch (Exception ignore) {
//                }
//            }, new Date(System.currentTimeMillis() + 1800_000));  //启动30分钟后开始周月报
        } catch (Exception ignore) {
        }
    }

    @Scheduled(cron = "0 0 13 ? * MON")
    public void weeklyTask() {
        runWithLock(WEEK_LOCK_KEY, () -> runPeriodAnalysisByDevice(null, null, true));
    }

    @Scheduled(cron = "0 0 14 1 * ?")
    public void monthlyTask() {
        runWithLock(MONTH_LOCK_KEY, () -> runPeriodAnalysisByDevice(null, null, false));
    }

    public void runPeriodAnalysisByDevice(Date start,
                                          Date end,
                                          boolean isWeek) {

        Date now = new Date();

        Date[] range = resolveRange(start, end, isWeek);
        Date totalStart = range[0];
        Date totalEnd = range[1];

        log.info("{}任务总区间：{} ～ {}", isWeek ? "周" : "月", DATE_FMT.get().format(totalStart), DATE_FMT.get().format(totalEnd));

        List<Period> periods = buildPeriods(totalStart, totalEnd, isWeek, now);
        if (periods.isEmpty()) {
            log.info("没有可处理的完整{}周期（总区间：{} ～ {}，当前时间：{}）",
                    isWeek ? "周" : "月", DATE_FMT.get().format(totalStart), DATE_FMT.get().format(totalEnd), DATE_FMT.get().format(now));
            return;
        }

        Date cleanStart = periods.get(0).start;
        Date cleanEnd = periods.get(periods.size() - 1).end;

        try {
            log.info("开始清理{}统计旧数据：{} ～ {}", isWeek ? "周" : "月", DATE_FMT.get().format(cleanStart), DATE_FMT.get().format(cleanEnd));
            if (isWeek)
                groupWeeklyReportService.removeReport(cleanStart, cleanEnd);
            else
                groupMonthlyReportService.removeReport(cleanStart, cleanEnd);
        } catch (Exception e) {
            log.error("清理{}统计旧数据失败", isWeek ? "周" : "月", e);
        }


        log.info("本次将处理 {} 个{}周期：{} ～ {}",
                periods.size(), isWeek ? "周" : "月", DATE_FMT.get().format(cleanStart), DATE_FMT.get().format(cleanEnd));

        List<DeviceGroup> deviceIds = deviceGroupService.list();

        for (DeviceGroup deviceId : deviceIds) {
            try {
                processDevicePeriods(deviceId, periods, isWeek);
            } catch (Exception e) {
                log.error("设备 {} {}统计失败", deviceId, isWeek ? "周" : "月", e);
            }
        }
    }

    private void processDevicePeriods(DeviceGroup deviceGroup, List<Period> periods, boolean isWeek) {
        DeviceContext ctx = loadDeviceContext(deviceGroup);
        log.info("开始处理设备 {} 的{}统计，周期数：{}", deviceGroup.getId(), isWeek ? "周" : "月", periods.size());
        for (Period p : periods) {
            try {
                log.info("设备 {} 处理{}区间：{} ～ {}", deviceGroup.getId(), isWeek ? "周" : "月", DATE_FMT.get().format(p.start), DATE_FMT.get().format(p.end));
                if (isWeek)
                    dealDeviceWeekPeriod(ctx, p.start, p.end);
                else
                    dealDeviceMonthlyPeriod(ctx, p.start, p.end);
            } catch (Exception e) {
                log.error("设备 {} {}统计失败：{} ～ {}", deviceGroup.getId(), isWeek ? "周" : "月", DATE_FMT.get().format(p.start), DATE_FMT.get().format(p.end), e);
            }
        }
    }

    private void dealDeviceWeekPeriod(DeviceContext ctx, Date start, Date end) throws Exception {
        log.info("设备 {} 周统计：{} ～ {}", ctx.getGroupId(), DATE_FMT.get().format(start), DATE_FMT.get().format(end));
        GroupWeeklyReport groupWeeklyReport = groupWeeklyReportService.GroupWeeklyReport(ctx.getGroupId(), start);
        if (groupWeeklyReport == null) {
            groupWeeklyReport = new GroupWeeklyReport();
            groupWeeklyReport.setGroupId(ctx.getGroupId());
            groupWeeklyReport.setDate(start);
            List<GroupDayReport> dayReports = groupDayReportService.selectHistoryByGroupId(ctx.getGroupId(), start, end);
            int age = ctx.getUserAge();
            int homeMotionOkCount = 0;
            int homeMaxLocation = 0;
            int homeLocation1Max = 0;
            int sleepGood = 0;
            int sleepLess = 0;
            int sleepMore = 0;
            int sleepQualityWorstCount = 0;
            int sleepQualityBadCount = 0;
            int sleepQualityNormalCount = 0;
            int sleepQualityGoodCount = 0;
            int wakeTotalCount = 0;
            int wakeDayCont = 0;
            int sleepToiletCount = 0;
            int sleepToiletLightCount = 0;
            int weekTypeLightOnCount = 0;
            int morningCookCount = 0;
            int afternoonCookCount = 0;
            int nightCookCount = 0;
            int toileUseCount = 0;
            int toileUserDayCount = 0;
            int showerCount = 0;
            int outTimeCount = 0;
            int outDayCount = 0;
            int napTimeCount = 0;
            int napDayCount = 0;
            for (GroupDayReport report : dayReports) {
                int motionInHomeCount = report.getMotionInHomeCount() == null ? 0 : report.getMotionInHomeCount();
                int outTime = report.getOutTime() == null ? 0 : report.getOutTime();
                int toileCount = report.getToiletCount() == null ? 0 : report.getToiletCount();
                int kitchenCount = report.getKitchenCount() == null ? 0 : report.getKitchenCount();
                int livingCount = report.getLivingCount() == null ? 0 : report.getLivingCount();
                int bedCount = report.getBedCount() == null ? 0 : report.getBedCount();
                int sleepMainQuality = report.getSleepMainQuality() == null ? 0 : report.getSleepMainQuality();
                int mainSleepTime = report.getSleepMainTime() == null ? 0 : report.getSleepMainTime();
                int wakeCount = report.getSleepWakeCount() == null ? 0 : report.getSleepWakeCount();
                int sleepToilet = report.getSleepToiletCount() == null ? 0 : report.getSleepToiletCount();
                int sleepToiletLight = report.getSleepToiletLightCount() == null ? 0 : report.getSleepToiletLightCount();
                int cookMark = report.getDayCookMark() == null ? 0 : report.getDayCookMark();
                int toileUse = report.getToiletUseCount() == null ? 0 : report.getToiletUseCount();
                int shower = report.getShowerCount() == null ? 0 : report.getShowerCount();
                int napTime = report.getSleepNapTime() == null ? 0 : report.getSleepNapTime();
                wakeTotalCount += wakeCount;
                if (wakeCount > 0)
                    wakeDayCont++;
                toileUseCount += toileUse;
                if (toileUse > 0)
                    toileUserDayCount++;
                if (shower > 0)
                    showerCount++;
                outTimeCount += outTime;
                if (outTime > 0)
                    outDayCount++;
                napTimeCount += napTime;
                if (napTime > 0)
                    napDayCount++;
                float totalMotion = outTime * 0.4f + motionInHomeCount;
                if (totalMotion >= 374) {
                    homeMotionOkCount++;
                }
                if (toileCount > homeLocation1Max) {
                    homeLocation1Max = toileCount;
                    homeMaxLocation = RoomType.BATHROOM.getCode();
                }
                if (kitchenCount > homeLocation1Max) {
                    homeLocation1Max = kitchenCount;
                    homeMaxLocation = RoomType.KITCHEN.getCode();
                }
                if (livingCount > homeLocation1Max) {
                    homeLocation1Max = livingCount;
                    homeMaxLocation = RoomType.LIVING_ROOM.getCode();
                }
                if (bedCount > homeLocation1Max) {
                    homeLocation1Max = bedCount;
                    homeMaxLocation = RoomType.BEDROOM.getCode();
                }

                if (sleepMainQuality >= 85) {
                    sleepQualityGoodCount++;
                } else if (sleepMainQuality >= 51) {
                    sleepQualityNormalCount++;
                } else if (sleepMainQuality >= 26) {
                    sleepQualityBadCount++;
                } else {
                    sleepQualityWorstCount++;
                }

                if (age > 80) {
                    if (mainSleepTime < 360) {
                        sleepLess++;
                    } else if (mainSleepTime > 420) {
                        sleepMore++;
                    } else {
                        sleepGood++;
                    }
                } else if (age > 70) {
                    if (mainSleepTime < 300) {
                        sleepLess++;
                    } else if (mainSleepTime > 360) {
                        sleepMore++;
                    } else {
                        sleepGood++;
                    }
                } else {
                    if (mainSleepTime < 240) {
                        sleepLess++;
                    } else if (mainSleepTime > 300) {
                        sleepMore++;
                    } else {
                        sleepGood++;
                    }
                }

                if (sleepToilet > 0)
                    sleepToiletCount++;
                if (sleepToiletLight > 0)
                    sleepToiletLightCount++;
                if (report.getSleepEndType() != null && (report.getSleepEndType() & 2) != 0)
                    weekTypeLightOnCount++;
                if ((cookMark & 1) != 0) {
                    morningCookCount++;
                }
                if ((cookMark & 2) != 0) {
                    afternoonCookCount++;
                }
                if ((cookMark & 4) != 0) {
                    nightCookCount++;
                }
            }
            groupWeeklyReport.setHomeMotionOkCount(homeMotionOkCount);
            groupWeeklyReport.setHomeMaxLocation(homeMaxLocation);
            groupWeeklyReport.setSleepTimeGoodCount(sleepGood);
            groupWeeklyReport.setSleepTimeMoreCount(sleepMore);
            groupWeeklyReport.setSleepTimeLessCount(sleepLess);
            groupWeeklyReport.setSleepQualityWorstCount(sleepQualityWorstCount);
            groupWeeklyReport.setSleepQualityBedCount(sleepQualityBadCount);
            groupWeeklyReport.setSleepQualityGoodCount(sleepQualityGoodCount);
            groupWeeklyReport.setSleepQualityNormalCount(sleepQualityNormalCount);
            groupWeeklyReport.setSleepWakeupCount(wakeDayCont == 0 ? 0 : (int) Math.ceil(wakeTotalCount * 1.0 / wakeDayCont));
            groupWeeklyReport.setSleepToiletCount(sleepToiletCount);
            groupWeeklyReport.setSleepToiletLightCount(sleepToiletLightCount);
            groupWeeklyReport.setSleepTypeLightCount(weekTypeLightOnCount);
            groupWeeklyReport.setMorningCookCount(morningCookCount);
            groupWeeklyReport.setAfternoonCookCount(afternoonCookCount);
            groupWeeklyReport.setNightCookCount(nightCookCount);
            groupWeeklyReport.setAverageToiletCount(toileUserDayCount == 0 ? 0 : (int) Math.ceil(toileUseCount * 1.0 / toileUserDayCount));
            groupWeeklyReport.setShowerCount(showerCount);
            groupWeeklyReport.setGoOutCount(outDayCount);
            groupWeeklyReport.setAverageOutTime(outDayCount == 0 ? 0 : (int) Math.ceil(outTimeCount * 1.0 / outDayCount / 60));
            groupWeeklyReport.setSleepNapCount(napDayCount);
            groupWeeklyReport.setAverageSleepNapTime(napDayCount == 0 ? 0 : (int) Math.ceil(napTimeCount * 1.0 / napDayCount / 60));
            groupWeeklyReportService.saveOrUpdate(groupWeeklyReport);
            String json = objectMapper.writeValueAsString(groupWeeklyReport);
            amqpTemplate.convertAndSend(MQConstants.Queue.Q_REPORT_MESSAGE
                    , json,
                    message -> {
                        message.getMessageProperties().setHeader("type", 2);
                        message.getMessageProperties().setHeader("age", ctx.getUserAge());
                        message.getMessageProperties().setHeader("disease", ctx.getUserDisease());
                        return message;
                    });
        }
    }

    private void dealDeviceMonthlyPeriod(DeviceContext ctx, Date start, Date end) throws JsonProcessingException {
        log.info("设备 {} 月统计：{} ～ {}", ctx.getGroupId(), DATE_FMT.get().format(start), DATE_FMT.get().format(end));
        GroupMonthlyReport groupMonthlyReport = groupMonthlyReportService.getReport(ctx.getGroupId(), start);
        if (groupMonthlyReport == null) {
            groupMonthlyReport = new GroupMonthlyReport();
            groupMonthlyReport.setGroupId(ctx.getGroupId());
            groupMonthlyReport.setDate(start);
            List<GroupDayReport> dayReports = groupDayReportService.selectHistoryByGroupId(ctx.getGroupId(), start, end);
            int age = ctx.getUserAge();
            int homeMotionOkCount = 0;
            int homeMotionBadCount = 0;
            Map<RoomType, Integer> sumMap = new EnumMap<>(RoomType.class);
            sumMap.put(RoomType.LIVING_ROOM, 0);
            sumMap.put(RoomType.BEDROOM, 0);
            sumMap.put(RoomType.KITCHEN, 0);
            sumMap.put(RoomType.BATHROOM, 0);
            int sleepGood = 0;
            int sleepLess = 0;
            int sleepMore = 0;
            int sleepQualityWorstCount = 0;
            int sleepQualityBadCount = 0;
            int sleepQualityNormalCount = 0;
            int sleepQualityGoodCount = 0;
            int wakeTotalCount = 0;
            int wakeDayCont = 0;
            int sleepToiletCount = 0;
            int sleepToiletLightCount = 0;
            int weekTypeLightOnCount = 0;
            int morningCookCount = 0;
            int afternoonCookCount = 0;
            int nightCookCount = 0;
            int toileUseCount = 0;
            int toileUserDayCount = 0;
            int showerCount = 0;
            int outTimeCount = 0;
            int outDayCount = 0;
            int napTimeCount = 0;
            int napDayCount = 0;
            for (GroupDayReport report : dayReports) {
                int motionInHomeCount = report.getMotionInHomeCount() == null ? 0 : report.getMotionInHomeCount();
                int outTime = report.getOutTime() == null ? 0 : report.getOutTime();
                float totalMotion = outTime * 0.4f + motionInHomeCount;
                int toileCount = report.getToiletCount() == null ? 0 : report.getToiletCount();
                int kitchenCount = report.getKitchenCount() == null ? 0 : report.getKitchenCount();
                int livingCount = report.getLivingCount() == null ? 0 : report.getLivingCount();
                int bedCount = report.getBedCount() == null ? 0 : report.getBedCount();
                int mainSleepTime = report.getSleepMainTime() == null ? 0 : report.getSleepMainTime();
                int sleepMainQuality = report.getSleepMainQuality() == null ? 0 : report.getSleepMainQuality();
                int wakeCount = report.getSleepWakeCount() == null ? 0 : report.getSleepWakeCount();
                int sleepToilet = report.getSleepToiletCount() == null ? 0 : report.getSleepToiletCount();
                int sleepToiletLight = report.getSleepToiletLightCount() == null ? 0 : report.getSleepToiletLightCount();
                int cookMark = report.getDayCookMark() == null ? 0 : report.getDayCookMark();
                int toileUse = report.getToiletUseCount() == null ? 0 : report.getToiletUseCount();
                int shower = report.getShowerCount() == null ? 0 : report.getShowerCount();
                int napTime = report.getSleepNapTime() == null ? 0 : report.getSleepNapTime();

                if (totalMotion >= 374) {
                    homeMotionOkCount++;
                } else {
                    homeMotionBadCount++;
                }
                sumMap.merge(RoomType.LIVING_ROOM, livingCount, Integer::sum);
                sumMap.merge(RoomType.KITCHEN, kitchenCount, Integer::sum);
                sumMap.merge(RoomType.BATHROOM, toileCount, Integer::sum);
                sumMap.merge(RoomType.BEDROOM, bedCount, Integer::sum);

                wakeTotalCount += wakeCount;
                if (wakeCount > 0)
                    wakeDayCont++;

                if (age > 80) {
                    if (mainSleepTime < 360) {
                        sleepLess++;
                    } else if (mainSleepTime > 420) {
                        sleepMore++;
                    } else {
                        sleepGood++;
                    }
                } else if (age > 70) {
                    if (mainSleepTime < 300) {
                        sleepLess++;
                    } else if (mainSleepTime > 360) {
                        sleepMore++;
                    } else {
                        sleepGood++;
                    }
                } else {
                    if (mainSleepTime < 240) {
                        sleepLess++;
                    } else if (mainSleepTime > 300) {
                        sleepMore++;
                    } else {
                        sleepGood++;
                    }
                }

                if (sleepMainQuality >= 85) {
                    sleepQualityGoodCount++;
                } else if (sleepMainQuality >= 51) {
                    sleepQualityNormalCount++;
                } else if (sleepMainQuality >= 26) {
                    sleepQualityBadCount++;
                } else {
                    sleepQualityWorstCount++;
                }

                if (sleepToilet > 0)
                    sleepToiletCount++;
                if (sleepToiletLight > 0)
                    sleepToiletLightCount++;

                if (report.getSleepEndType() != null && (report.getSleepEndType() & 2) != 0)
                    weekTypeLightOnCount++;

                if ((cookMark & 1) != 0) {
                    morningCookCount++;
                }
                if ((cookMark & 2) != 0) {
                    afternoonCookCount++;
                }
                if ((cookMark & 4) != 0) {
                    nightCookCount++;
                }

                toileUseCount += toileUse;
                if (toileUse > 0)
                    toileUserDayCount++;
                if (shower > 0)
                    showerCount++;
                outTimeCount += outTime;
                if (outTime > 0)
                    outDayCount++;
                napTimeCount += napTime;
                if (napTime > 0)
                    napDayCount++;

            }
            List<Map.Entry<RoomType, Integer>> sorted =
                    sumMap.entrySet().stream()
                            .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                            .collect(Collectors.toList());
            groupMonthlyReport.setHomeMotionOkCount(homeMotionOkCount);
            groupMonthlyReport.setHomeMotionBedCount(homeMotionBadCount);
            if (sorted.get(0).getValue() != 0) {
                groupMonthlyReport.setHomeMaxLocation1(sorted.get(0).getKey().getCode());
            }
            if (sorted.get(1).getValue() != 0) {
                groupMonthlyReport.setHomeMaxLocation2(sorted.get(1).getKey().getCode());
            }
            groupMonthlyReport.setSleepTimeGoodCount(sleepGood);
            groupMonthlyReport.setSleepTimeMoreCount(sleepMore);
            groupMonthlyReport.setSleepTimeLessCount(sleepLess);
            groupMonthlyReport.setSleepQualityWorstCount(sleepQualityWorstCount);
            groupMonthlyReport.setSleepQualityBedCount(sleepQualityBadCount);
            groupMonthlyReport.setSleepQualityGoodCount(sleepQualityGoodCount);
            groupMonthlyReport.setSleepQualityNormalCount(sleepQualityNormalCount);
            groupMonthlyReport.setSleepWakeupCount(wakeDayCont == 0 ? 0 : (int) Math.ceil(wakeTotalCount * 1.0 / wakeDayCont));
            groupMonthlyReport.setSleepToiletCount(sleepToiletCount);
            groupMonthlyReport.setSleepToiletLightCount(sleepToiletLightCount);
            groupMonthlyReport.setSleepTypeLightCount(weekTypeLightOnCount);
            groupMonthlyReport.setMorningCookCount(morningCookCount);
            groupMonthlyReport.setAfternoonCookCount(afternoonCookCount);
            groupMonthlyReport.setNightCookCount(nightCookCount);
            groupMonthlyReport.setAverageToiletCount(toileUserDayCount == 0 ? 0 : (int) Math.ceil(toileUseCount * 1.0 / toileUserDayCount));
            groupMonthlyReport.setShowerCount(showerCount);
            groupMonthlyReport.setGoOutCount(outDayCount);
            groupMonthlyReport.setAverageOutTime(outDayCount == 0 ? 0 : (int) Math.ceil(outTimeCount * 1.0 / outDayCount / 60));
            groupMonthlyReport.setSleepNapCount(napDayCount);
            groupMonthlyReport.setAverageSleepNapTime(napDayCount == 0 ? 0 : (int) Math.ceil(napTimeCount * 1.0 / napDayCount / 60));
            groupMonthlyReportService.saveOrUpdate(groupMonthlyReport);
            String json = objectMapper.writeValueAsString(groupMonthlyReport);
            amqpTemplate.convertAndSend(MQConstants.Queue.Q_REPORT_MESSAGE
                    , json,
                    message -> {
                        message.getMessageProperties().setHeader("type", 3);
                        message.getMessageProperties().setHeader("age", ctx.getUserAge());
                        message.getMessageProperties().setHeader("disease", ctx.getUserDisease());
                        return message;
                    });
        }
    }

    /* =====================================================
     * 生成周期列表：支持跨多个周/月
     * - 只保留“完整周期”（周期结束 <= now）
     * - 且周期在 [totalStart, totalEnd] 内
     * ===================================================== */
    private List<Period> buildPeriods(Date totalStart,
                                      Date totalEnd,
                                      boolean isWeek,
                                      Date now) {

        List<Period> list = new ArrayList<>();

        // 从对齐后的周期起点开始滚动
        Date cursor = totalStart;

        while (true) {
            Date periodStart = isWeek ? TimeUtils.alignWeekStart(cursor) : TimeUtils.alignMonthStart(cursor);
            Date periodEnd = isWeek ? TimeUtils.alignWeekEnd(cursor) : TimeUtils.alignMonthEnd(cursor);

            // 超出用户指定 end：终止
            if (periodStart.after(totalEnd)) {
                break;
            }

            // 周期开始在未来：终止（后面的更未来）
            if (!periodStart.before(now)) {
                break;
            }

            // 不完整周期：终止（后面的也只会更晚）
            if (periodEnd.after(now)) {
                break;
            }

            // 该周期在区间内，收集
            list.add(new Period(periodStart, periodEnd));

            // 下一周期（用 periodStart 推进更稳）
            cursor = isWeek ? TimeUtils.addDays(periodStart, 7) : TimeUtils.addMonths(periodStart, 1);
        }
        return list;
    }

    private Date[] resolveRange(Date start, Date end, boolean isWeek) {

        Calendar cal = Calendar.getInstance();
        Date now = new Date();

        // =============================
        // 情况 A：start == null
        // - end == null → 以 now 为基准
        // - end != null → 以 end 为基准
        // 都取“上一个完整周期”
        // =============================
        if (start == null) {

            Date anchor = (end != null) ? end : now;
            cal.setTime(anchor);
            TimeUtils.setToDayStart(cal);

            if (isWeek) {
                // 上一个完整周
                cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
                cal.add(Calendar.WEEK_OF_YEAR, -1);
                start = cal.getTime();

                cal.add(Calendar.DAY_OF_WEEK, 6);
                TimeUtils.setToDayEnd(cal);
                end = cal.getTime();
            } else {
                // 上一个完整月
                cal.set(Calendar.DAY_OF_MONTH, 1);
                Date firstDayOfAnchorMonth = cal.getTime();

                cal.add(Calendar.MONTH, -1);
                start = cal.getTime();

                cal.setTime(firstDayOfAnchorMonth);
                cal.add(Calendar.MILLISECOND, -1);
                end = cal.getTime();
            }
        }

        // =============================
        // 情况 B：start != null && end == null
        // → start 所在的完整周期
        // =============================
        else if (end == null) {

            if (isWeek) {
                start = TimeUtils.alignWeekStart(start);
                end = TimeUtils.alignWeekEnd(start);
            } else {
                start = TimeUtils.alignMonthStart(start);
                end = TimeUtils.alignMonthEnd(start);
            }
        }

        // =============================
        // 情况 C：start != null && end != null
        // → 显式区间，允许跨周期
        // =============================
        else {
            start = isWeek ? TimeUtils.alignWeekStart(start) : TimeUtils.alignMonthStart(start);
            end = isWeek ? TimeUtils.alignWeekEnd(end) : TimeUtils.alignMonthEnd(end);
        }

        return new Date[]{start, end};
    }

    private void runWithLock(String lockKey, Runnable task) {

        if (redisson == null) {
            task.run();
            return;
        }

        RLock lock = redisson.getLock(lockKey);
        boolean locked = false;

        try {
            locked = lock.tryLock(2, 20, TimeUnit.MINUTES);
            if (!locked) {
                log.warn("未获取到锁：{}", lockKey);
                return;
            }
            task.run();
        } catch (Exception e) {
            log.error("任务执行异常", e);
        } finally {
            if (locked && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    private DeviceContext loadDeviceContext(DeviceGroup deviceGroup) {
        return new DeviceContext(deviceGroup, userDeviceGroupService, userInfoService, surveyAnswerService, personCalculationFactory);
    }

    @Data
    private static class DeviceContext {
        private final Integer groupId;
        private Integer userAge;
        private Integer roomSize;
        private List<UserInfo> userInfos;
        private ArrayList<Integer> userDisease;
        private BasePersonCalculation personCalculation;

        public DeviceContext(DeviceGroup deviceGroup, UserDeviceGroupService userDeviceGroupService, UserInfoService userInfoService, SurveyAnswerService surveyAnswerService, PersonCalculationFactory personCalculationFactory) {
            this.groupId = deviceGroup.getId();
            this.userInfos = new ArrayList<>();
            this.userAge = 50;
            this.userDisease = new ArrayList<>();
            this.roomSize = 80;
            UserDeviceGroup userDeviceGroup = userDeviceGroupService.selectByGroupId(groupId);
            if (userDeviceGroup != null && userDeviceGroup.getUserId() != null) {
                userInfos = userInfoService.getByUserId(userDeviceGroup.getUserId());
                List<SurveyAnswer> surveyAnswers = surveyAnswerService.selectLatestByUserAndQuestions(userDeviceGroup.getUserId(), Arrays.asList(4, 17));
                if (surveyAnswers != null && !surveyAnswers.isEmpty()) {
                    for (SurveyAnswer surveyAnswer : surveyAnswers) {
                        if (surveyAnswer.getQuestionId() == 4) {
                            Integer age = TimeUtils.calculateAge(surveyAnswer.getValue());
                            if (age != null) {
                                userAge = age;
                            }
                        } else if (surveyAnswer.getQuestionId() == 17 && surveyAnswer.getKey() != null) {
                            userDisease.add(surveyAnswer.getKey());
                        } else if (surveyAnswer.getQuestionId() == 72 && surveyAnswer.getValue() != null) {
                            try {
                                int size = Integer.parseInt(surveyAnswer.getValue());
                                if (size >= 10 && size <= 80)
                                    roomSize = size;
                            } catch (Exception ignore) {
                            }
                        }
                    }
                }
            }
            this.personCalculation = personCalculationFactory.buildCalculation(userAge, roomSize);
        }
    }

    private static class Period {
        final Date start;
        final Date end;

        Period(Date start, Date end) {
            this.start = start;
            this.end = end;
        }
    }

}