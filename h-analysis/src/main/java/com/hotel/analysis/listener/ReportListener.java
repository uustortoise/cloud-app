package com.hotel.analysis.listener;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hotel.analysis.service.GroupReportContentService;
import com.hotel.analysis.service.GroupWeeklyReportService;
import com.hotel.common.constants.MQConstants;
import com.hotel.common.utils.DiseaseTextHelper;
import com.hotel.model.user.GroupDayReport;
import com.hotel.model.user.GroupMonthlyReport;
import com.hotel.model.user.GroupReportContent;
import com.hotel.model.user.GroupWeeklyReport;
import com.rabbitmq.client.Channel;
import io.github.pigmesh.ai.deepseek.core.DeepSeekClient;
import io.github.pigmesh.ai.deepseek.core.chat.ChatCompletionRequest;
import io.github.pigmesh.ai.deepseek.core.chat.ChatCompletionResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.util.TextUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@Slf4j
public class ReportListener {

    @Autowired
    private GroupReportContentService groupReportContentService;
    @Autowired
    private GroupWeeklyReportService groupWeeklyReportService;
    @Autowired
    private DeepSeekClient deepSeekClient;
    @Autowired
    private ObjectMapper objectMapper;

    @RabbitListener(queues = MQConstants.Queue.Q_REPORT_MESSAGE_DEAD, ackMode = "MANUAL")
    public void handleDeadMessage(Channel channel, Message message) throws Exception {
        channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
    }

    @RabbitListener(queues = MQConstants.Queue.Q_REPORT_MESSAGE, ackMode = "AUTO", containerFactory = "reportRabbitListenerContainerFactory")
    public void handleMessage(Message messages, Channel channel) throws Exception {

        Map<String, Object> headers = messages.getMessageProperties().getHeaders();
        int type = (int) headers.get("type");
        if (type == 0) {  //重新计算日报

        } else if (type == 1) {  //日报
            int userAge = (int) headers.getOrDefault("age", 0);
            List<Integer> userDisease = null;
            Object header = headers.get("disease");
            if (header instanceof List<?>) {
                List<?> list = (List<?>) header;
                userDisease = list.stream()
                        .map(e -> (Integer) e).collect(Collectors.toList());
            }
            GroupDayReport groupDayReport = objectMapper.readValue(messages.getBody(), GroupDayReport.class);

            ChatCompletionRequest request = ChatCompletionRequest.builder()
                    .model("deepseek-chat") // 必须加上
                    .addUserMessage(buildHealthDayReportContent(groupDayReport, userAge, userDisease))
                    .build();
            ChatCompletionResponse resp = deepSeekClient.chatCompletion(request).execute();
            if (resp != null) {
                GroupReportContent groupReportContent = groupReportContentService.getReport(groupDayReport.getGroupId()
                        , (byte) type, groupDayReport.getDate());
                if (groupReportContent == null) {
                    groupReportContent = new GroupReportContent();
                }
                String result = resp.content().replaceFirst("^(（.*?）|【.*?】|\\(.*?\\))", "").trim();
                if (StringUtils.isNotBlank(result)) {
                    request = ChatCompletionRequest.builder()
                            .model("deepseek-chat")
                            .addUserMessage(result + "\n\n根据上面写50字精简重点总结, 有病症需要包括对病症或病情影响, 什么不当不良习惯和什么环境会影响病情, 只要总结内容")
                            .build();
                    resp = deepSeekClient.chatCompletion(request).execute();
                    if (resp != null) {
                        String summary = resp.content().replaceFirst("^(（.*?）|【.*?】|\\(.*?\\))", "").trim();
                        groupReportContent.setGroupId(groupDayReport.getGroupId());
                        groupReportContent.setReportType((byte) type);
                        groupReportContent.setReportDate(groupDayReport.getDate());
                        groupReportContent.setSummary(summary);
                        groupReportContent.setContent(result);
                        groupReportContentService.saveOrUpdate(groupReportContent);
                        channel.basicAck(messages.getMessageProperties().getDeliveryTag(), false);
                    }

                }
            }
        } else if (type == 2) { //周报
            int userAge = (int) headers.getOrDefault("age", 0);
            List<Integer> userDisease = null;
            Object header = headers.get("disease");
            if (header instanceof List<?>) {
                List<?> list = (List<?>) header;
                userDisease = list.stream()
                        .map(e -> (Integer) e).collect(Collectors.toList());
            }
            GroupWeeklyReport groupWeeklyReport = objectMapper.readValue(messages.getBody(), GroupWeeklyReport.class);
            ChatCompletionRequest request = ChatCompletionRequest.builder()
                    .model("deepseek-chat") // 必须加上
                    .addUserMessage(buildHealthWeekReportContent(groupWeeklyReport, userAge, userDisease))
                    .build();
            requestChatResult(messages, channel, request, groupWeeklyReport.getGroupId(), groupWeeklyReport.getDate(), (byte) type);
        } else if (type == 3) { //月报
            int userAge = (int) headers.getOrDefault("age", 0);
            List<Integer> userDisease = null;
            Object header = headers.get("disease");
            if (header instanceof List<?>) {
                List<?> list = (List<?>) header;
                userDisease = list.stream()
                        .map(e -> (Integer) e).collect(Collectors.toList());
            }
            GroupMonthlyReport groupMonthlyReport = objectMapper.readValue(messages.getBody(), GroupMonthlyReport.class);
            ChatCompletionRequest request = ChatCompletionRequest.builder()
                    .model("deepseek-chat") // 必须加上
                    .addUserMessage(buildHealthMonthReportContent(groupMonthlyReport, userAge, userDisease))
                    .build();
            requestChatResult(messages, channel, request, groupMonthlyReport.getGroupId(), groupMonthlyReport.getDate(), type);
        }
    }

    private void requestChatResult(Message messages, Channel channel, ChatCompletionRequest request, Integer groupId, Date date, int type) throws IOException {
        ChatCompletionResponse resp = deepSeekClient.chatCompletion(request).execute();
        if (resp != null) {
            String result = resp.content().replaceFirst("^(（.*?）|【.*?】|\\(.*?\\))|\\*\\*[^*]+\\*\\*", "").replaceAll("\\*\\*(.*?)\\*\\*", "$1").trim();
            if (StringUtils.isNotBlank(result)) {
                GroupReportContent groupReportContent = groupReportContentService.getReport(groupId
                        , (byte) type, date);
                if (groupReportContent == null) {
                    groupReportContent = new GroupReportContent();
                }
                groupReportContent.setGroupId(groupId);
                groupReportContent.setReportType((byte) type);
                groupReportContent.setReportDate(date);
                groupReportContent.setContent(result);
                groupReportContent.setSummary("");
                groupReportContentService.saveOrUpdate(groupReportContent);
                channel.basicAck(messages.getMessageProperties().getDeliveryTag(), false);
            }
        }
    }


    public String buildHealthDayReportContentConst(GroupDayReport report, int age, List<Integer> disease) {
        return "你的角色是一位護理員, 請用不多於400字以繁體詳細顯示以下用戶昨天的生活習慣影響健康，不需要跟我交互，直接給結果內容，不需要標題等額外資訊，回答中不要顯示具體年齡和數字\n" +
                "條件:老人\n" +
                "性別: 男\n" +
                "年齡: 70歲\n" +
                "病歷: 糖尿病, 高血壓\n" +
                "家中活動量: 不足\n" +
                "日間家中主要活動範圍: 客廳\n" +
                "昨晚夜間主睡眠時間: 多於7小時，睡眠質素差, 睡眠期間醒來2次, 去了2次洗手間, 去洗手間有開燈\n" +
                "起床原因: 起床時光照較低\n" +
                "飲食(注意不要寫缺席):  於早餐時段有外出或煮食跡像, 於午餐時段有外出或煮食跡像, 於晚餐時段沒有外出或煮食跡像\n" +
                "日間生活習慣: 洗手間使用次數為9, 當天有洗澡, 外出時間: 約1小時,\n" +
                "日間午睡時間: 約1小時\n";
    }

    public String buildHealthDayReportContent(GroupDayReport report, int age, List<Integer> disease) {
        if (report.getGroupId() != null && report.getGroupId() == 9) {
            return buildHealthDayReportContentConst(report, age, disease);
        }
        StringBuilder sb = new StringBuilder();
        sb.append("(你的角色是一位护理员, 请用不多于400字以繁体详细显示以下用户生活习惯影响健康，不需要跟我交互，直接给结果内容，不需要标题等额外资讯，回答中不要显示具体年龄)\n" +
                "条件: 老人\n年龄: ");
        sb.append(age <= 0 ? "小于60" : age).append("岁").append("\n");

        if (disease != null && !disease.isEmpty()) {
            int index = 0;
            for (int id : disease) {
                String name = DiseaseTextHelper.DISEASE_MAP.getOrDefault(id, "");
                if (!name.isEmpty()) {
                    if (index == 0) {
                        sb.append("病历: ");
                    }
                    index++;
                    sb.append(index).append(".").append(name).append("，");
                }
            }
            if (index > 0) {
                sb.deleteCharAt(sb.length() - 1).append("\n");
            }
        }

        sb.append("家中活动量: ");
        int motionInHomeCount = report.getMotionInHomeCount() == null ? 0 : report.getMotionInHomeCount();
        int outTime = report.getOutTime() == null ? 0 : report.getOutTime();
        float totalMotion = outTime * 0.4f + motionInHomeCount;
        if (totalMotion < 374) {
            sb.append("不足\n");
        } else {
            sb.append("足够\n");
        }

        String activityLocation = getActivityLocation(report);
        if (!TextUtils.isEmpty(activityLocation)) {
            sb.append("日间家中主要活动范围: ").append(activityLocation).append("\n");
        }

        Integer sleepMinutes = report.getSleepMainTime();
        if (sleepMinutes != null) {
            sb.append("昨晚睡眠时间: 约").append(sleepMinutes / 60f).append("小时，");
            sb.append("睡眠质量");
            int sleepMainQuality = report.getSleepMainQuality() == null ? 0 : report.getSleepMainQuality();
            if (sleepMainQuality >= 85) {
                sb.append("良好(较多转身)，");
            } else if (sleepMainQuality >= 51) {
                sb.append("正常，");
            } else if (sleepMainQuality >= 26) {
                sb.append("差(较多转身)，");
            } else {
                sb.append("极差(较多转身而且醒过来一次)，");
            }
            sb.append("睡眠期间醒来").append(report.getSleepWakeCount() == null ? 0 : report.getSleepWakeCount()).append("次，");
            int sleepToiletCount = report.getSleepToiletCount() == null ? 0 : report.getSleepToiletCount();
            int sleepToiletLightCount = report.getSleepToiletLightCount() == null ? 0 : report.getSleepToiletLightCount();
            sb.append("去了").append(sleepToiletCount).append("次去洗手间");
            if (sleepToiletCount > 0) {
                sb.append("，去洗手间").append(sleepToiletLightCount > 0 ? "有" : "没有").append("开灯(需要考虑跌倒风险)\n");
            } else {
                sb.append("\n");
            }
        }

        int sleepWakeType = report.getSleepEndType() == null ? 0 : report.getSleepEndType();
        if (sleepWakeType != 0) {
            sb.append("起床原因:");
            sb.append((sleepWakeType & 2) == 0 ? "光照较低，" : "光照较高，");
            sb.append((sleepWakeType & 1) == 0 ? "没有异常声音" : "有异常声音\n");
        } else {
            sb.append("起床原因:光照较低，没有异常声音\n");
        }

        int cookMark = report.getDayCookMark() == null ? 0 : report.getDayCookMark();
        sb.append("饮食(注意不要写缺席): ");
        if ((cookMark & 1) == 0) {
            sb.append("关于早餐时段没有外出或煮食迹象，");
        } else {
            sb.append("关于早餐时段有外出或煮食迹象，");
        }
        if ((cookMark & 2) == 0) {
            sb.append("关于午餐时段没有外出或煮食迹象，");
        } else {
            sb.append("关于午餐时段有外出或煮食迹象，");
        }
        if ((cookMark & 4) == 0) {
            sb.append("关于晚餐时段没有外出或煮食迹象\n");
        } else {
            sb.append("关于晚餐时段有外出或煮食迹象\n");
        }

        sb.append("日间生活习惯: 洗手间使用次数为").append(report.getToiletUseCount() == null ? 0 : report.getToiletUseCount()).append("，");
        int showerCount = report.getShowerCount() == null ? 0 : report.getShowerCount();
        sb.append(showerCount > 0 ? "当天有洗澡，" : "当天没有洗澡，");
        sb.append("外出时间: ");
        if (report.getOutCount() == null || report.getOutCount() == 0) {
            sb.append("没有\n");
        } else {
            sb.append(report.getOutCount() / 60f).append("小时\n");
        }
        if (report.getSleepNapTime() == null || report.getSleepNapTime() == 0) {
            sb.append("日间午睡时间：没有\n");
        } else {
            sb.append("日间午睡时间：约").append(report.getOutCount() / 60f).append("小时\n");
        }
//        sb.append("日间家中环境: ");
//        sb.append("二氧化碳浓度").append((report.getCo2() == null || report.getCo2() <= 1) ? "正常" : "不正常").append("，");
//        sb.append("温度").append((report.getTemperature() == null || report.getCo2() <= 1) ? "正常" : "不正常").append("，");
//        sb.append("噪音").append((report.getSound() == null || report.getCo2() <= 1) ? "正常" : "不正常").append("，");
//        sb.append("湿度").append((report.getHumidity() == null || report.getHumidity() <= 1) ? "正常" : "不正常").append("，");
        return sb.toString();
    }

    private static @NotNull String getActivityLocation(GroupDayReport report) {
        String activityLocation = "";
        int activityLocationTime = 0;
        if (report.getKitchenCount() != null && report.getKitchenCount() != 0 && report.getKitchenCount() >= activityLocationTime) {
            activityLocationTime = report.getKitchenCount();
            activityLocation = "厨房";
        }
        if (report.getToiletCount() != null && report.getToiletCount() != 0 && report.getToiletCount() >= activityLocationTime) {
            activityLocationTime = report.getToiletCount();
            activityLocation = "洗手间";
        }
        if (report.getLivingCount() != null && report.getLivingCount() != 0 && report.getLivingCount() >= activityLocationTime) {
            activityLocationTime = report.getLivingCount();
            activityLocation = "客厅";
        }
        if (report.getBedCount() != null && report.getBedCount() != 0 && report.getBedCount() >= activityLocationTime) {
            activityLocationTime = report.getBedCount();
            activityLocation = "卧室";
        }
        return activityLocation;
    }

    public String buildHealthWeekReportContent(GroupWeeklyReport report, int age, List<Integer> disease) {
        StringBuilder sb = new StringBuilder();

        sb.append("你的角色是一位護理員，請用不多於400字以繁體詳細顯示以下用戶一周的生活習慣影響健康，");
        sb.append("不需要跟我交互，直接給結果內容，不需要標題等額外資訊，");
        sb.append("回答中不要顯示具體年齡和數字。\n");

        sb.append("條件：老人\n年龄：");
//        sb.append("性別：男\n");
        sb.append(age <= 0 ? "小于60" : age).append("岁").append("\n");

        if (disease != null && !disease.isEmpty()) {
            int index = 0;
            for (int id : disease) {
                String name = DiseaseTextHelper.DISEASE_MAP.getOrDefault(id, "");
                if (!name.isEmpty()) {
                    if (index == 0) {
                        sb.append("病歷：");
                    }
                    index++;
                    sb.append(index).append(".").append(name).append("，");
                }
            }
            if (index > 0) {
                sb.deleteCharAt(sb.length() - 1).append("\n");
            }
        }

        if (report.getHomeMotionOkCount() != null) {
            sb.append("一周家中活動量：").append(report.getHomeMotionOkCount()).append("天合適\n");
        }

        // 活动区域
        if (report.getHomeMaxLocation() != null) {
            String location = mapLocation(report.getHomeMaxLocation());
            if (!location.isEmpty()) {
                sb.append("一周日間家中主要活動範圍：多在").append(location).append("\n");
            }
        }

        String sleepLessStr;
        String sleepMoreStr;
        if (age > 80) {
            sleepLessStr = "天少於4小時, ";
            sleepMoreStr = "天多於5小時, ";
        } else if (age > 70) {
            sleepLessStr = "天少於5小時, ";
            sleepMoreStr = "天多於6小時, ";
        } else {
            sleepLessStr = "天少於6小時, ";
            sleepMoreStr = "天多於7小時, ";
        }

        sb.append("一周夜間主睡眠時間: ")
                .append(report.getSleepTimeLessCount()).append(sleepLessStr)
                .append(report.getSleepTimeMoreCount()).append(sleepMoreStr)
                .append(report.getSleepQualityWorstCount()).append("天睡眠質素差, ")
                .append(report.getSleepQualityNormalCount()).append("天睡眠質素正常, ")
                .append("平均睡眠期間醒來")
                .append(report.getSleepWakeupCount()).append("次, ")
                .append(report.getSleepToiletCount()).append("日去了洗手間,")
                .append("去洗手間")
                .append(report.getSleepToiletLightCount() != null && report.getSleepToiletLightCount() > 0 ? "有" : "沒有")
                .append("開燈\n");

        sb.append("一周起床原因: 起床時光照偏高").append(report.getSleepTypeLightCount()).append("天\n");

        sb.append("一周飲食(注意不要寫缺席): ")
                .append(report.getMorningCookCount()).append("天於早餐時段有外出或煮食跡像, ")
                .append(report.getAfternoonCookCount()).append("天於午餐時段有煮食跡像, ")
                .append(report.getNightCookCount()).append("天於晚餐時段未有外出或煮食跡像\n");

        sb.append("一周生活習慣: ")
                .append("平均每日洗手間使用次數為")
                .append(report.getAverageToiletCount()).append(", ")
                .append(report.getShowerCount()).append("天有洗澡, ")
                .append(report.getGoOutCount()).append("天有外出, ")
                .append("平均外出時間:約")
                .append(report.getAverageOutTime()).append("小時\n");

        sb.append("一周日間午睡時間: ")
                .append(report.getSleepNapCount()).append("天, ")
                .append("平均約")
                .append(report.getAverageSleepNapTime()).append("小時");

        return sb.toString();
    }

    public String buildHealthMonthReportContent(GroupMonthlyReport report, int age, List<Integer> disease) {
        StringBuilder sb = new StringBuilder();

        sb.append("你的角色是一位護理員，請用不多於400字以繁體詳細顯示以下用戶一個月的生活習慣影響健康，");
        sb.append("不需要跟我交互，直接給結果內容，不需要標題等額外資訊，");
        sb.append("回答中不要顯示具體年齡和數字。\n");

        sb.append("條件：老人\n年龄：");
        sb.append(age <= 0 ? "小于60" : age).append("岁").append("\n");

        if (disease != null && !disease.isEmpty()) {
            int index = 0;
            for (int id : disease) {
                String name = DiseaseTextHelper.DISEASE_MAP.getOrDefault(id, "");
                if (!name.isEmpty()) {
                    if (index == 0) {
                        sb.append("病歷：");
                    }
                    index++;
                    sb.append(index).append(".").append(name).append("，");
                }
            }
            if (index > 0) {
                sb.deleteCharAt(sb.length() - 1).append("\n");
            }
        }

        if (report.getHomeMotionOkCount() != null || report.getHomeMotionBedCount() != null) {
            sb.append("一個月家中活動量：")
                    .append(report.getHomeMotionOkCount()).append("天合適, ")
                    .append(report.getHomeMotionBedCount()).append("天不足\n");
        }

        if (report.getHomeMaxLocation1() != null) {
            String loc1 = mapLocation(report.getHomeMaxLocation1());
            String loc2 = mapLocation(report.getHomeMaxLocation2());
            if (!loc1.isEmpty()) {
                sb.append("一個月日間家中主要活動範圍：")
                        .append("多在").append(loc1);
                if (!loc2.isEmpty()) {
                    sb.append("，其次多在").append(loc2).append("\n");
                }
            }
        }

        String sleepLessStr;
        String sleepNormalStr;
        String sleepMoreStr;
        if (age > 80) {
            sleepLessStr = "天少於4小時, ";
            sleepNormalStr = "天約5小時, ";
            sleepMoreStr = "天多於5小時, ";
        } else if (age > 70) {
            sleepLessStr = "天少於5小時, ";
            sleepNormalStr = "天約6小時, ";
            sleepMoreStr = "天多於6小時, ";
        } else {
            sleepLessStr = "天少於6小時, ";
            sleepNormalStr = "天約7小時, ";
            sleepMoreStr = "天多於7小時, ";
        }

        sb.append("一個月夜間主睡眠時間：")
                .append(report.getSleepTimeLessCount()).append(sleepLessStr)
                .append(report.getSleepTimeMoreCount()).append(sleepMoreStr)
                .append(report.getSleepTimeGoodCount()).append(sleepNormalStr)
                .append(report.getSleepQualityWorstCount()).append("天睡眠質素差, ")
                .append(report.getSleepQualityNormalCount()).append("天睡眠質素正常, ")
                .append("平均睡眠期間醒來")
                .append(report.getSleepWakeupCount()).append("次, ")
                .append(report.getSleepToiletCount()).append("天去了洗手間, ")
                .append("去洗手間")
                .append(report.getSleepToiletLightCount() != null && report.getSleepToiletLightCount() > 0 ? "有" : "沒有")
                .append("開燈\n");
        if (report.getSleepTypeLightCount() != null) {
            sb.append("一個月起床原因：")
                    .append(report.getSleepTypeLightCount())
                    .append("天起床時光照偏高\n");
        }
        sb.append("一個月飲食(注意不要寫缺席)：")
                .append(report.getMorningCookCount()).append("天於早餐時段有外出或煮食跡像, ")
                .append(report.getAfternoonCookCount()).append("天於午餐時段有煮食跡像, ")
                .append(report.getNightCookCount()).append("天於晚餐時段未有外出或煮食跡像\n");
        sb.append("一個月生活習慣：")
                .append("平均每日洗手間使用次數為")
                .append(report.getAverageToiletCount()).append(", ")
                .append(report.getShowerCount()).append("天有洗澡, ")
                .append(report.getGoOutCount()).append("天有外出, ")
                .append("平均外出時間約")
                .append(report.getAverageOutTime()).append("小時\n");
        sb.append("一個月日間午睡時間：")
                .append(report.getSleepNapCount()).append("天, ")
                .append("平均約")
                .append(report.getAverageSleepNapTime()).append("小時");

        return sb.toString();
    }

    private String mapLocation(Integer loc) {
        if (loc == null) return "";
        switch (loc) {
            case 1:
                return "客廳";
            case 2:
                return "臥室";
            case 3:
                return "廚房";
            case 4:
                return "洗手間";
            default:
                return "";
        }
    }

    public static void main(String[] args) {
//        System.out.printf(new ReportListener().buildHealthDayReportContent(new GroupDayReport(), 60, new ArrayList<>()));
//        System.out.printf(new ReportListener().buildHealthWeekReportContent(new GroupWeeklyReport(), 60, new ArrayList<>()));

    }

}
