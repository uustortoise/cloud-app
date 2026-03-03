package com.hotel.manage.chat.context;

import com.hotel.common.utils.DiseaseTextHelper;
import com.hotel.model.user.GroupDayReport;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Locale;

public class HealthContextAssembler {

    public static String buildContext(List<GroupDayReport> reports, List<Integer> userDisease, int userAge, int roomSize, int gender) {

        GroupDayReport d0 = null;
        GroupDayReport d1 = null;
        GroupDayReport d2 = null;

        if (reports != null) {
            if (reports.size() > 0) d0 = reports.get(0);
            if (reports.size() > 1) d1 = reports.get(1);
            if (reports.size() > 2) d2 = reports.get(2);
        }

        StringBuilder sb = new StringBuilder();

        sb.append("患者基本資訊：\n");

        sb.append("[性別] ");
        if (gender == 0) {
            sb.append("男");
        } else if (gender == 1) {
            sb.append("女");
        } else {
            sb.append("—");
        }
        sb.append("\n");

        sb.append("[年齡] ");
        sb.append(userAge > 0 ? userAge + "歲" : "—");
        sb.append("\n");

        sb.append("[病歷] ");
        if (userDisease != null && !userDisease.isEmpty()) {
            String diseaseText = DiseaseTextHelper.buildDiseaseSummary(userDisease);
            sb.append(diseaseText != null && !diseaseText.isEmpty() ? diseaseText : "—");
        } else {
            sb.append("—");
        }
        sb.append("\n");

        sb.append("\n過去3日生活資料：\n\n");

        sb.append("| 指标 | 昨天／昨晚 | 前天／前晚 | 大前天／大前晚 |\n");
        sb.append("|---|---|---|---|\n");

        appendRow(sb, "平均家中活動量",
                activityLevel(d0),
                activityLevel(d1),
                activityLevel(d2));

        appendRow(sb, "日間家中主要活動範圍",
                getActivityLocationSafe(d0),
                getActivityLocationSafe(d1),
                getActivityLocationSafe(d2));

        appendRow(sb, "夜間主睡眠時間",
                sleepSummary(d0),
                sleepSummary(d1),
                sleepSummary(d2));

        appendRow(sb, "夜間主睡眠時洗手間情況",
                nightToiletSummary(d0),
                nightToiletSummary(d1),
                nightToiletSummary(d2));

        appendRow(sb, "飲食(注意不要写缺席)",
                mealSummary(d0),
                mealSummary(d1),
                mealSummary(d2));

        appendRow(sb, "日間午睡時間",
                napSummary(d0),
                napSummary(d1),
                napSummary(d2));

        appendRow(sb, "日間生活習慣",
                dayHabitSummary(d0),
                dayHabitSummary(d1),
                dayHabitSummary(d2));

        appendRow(sb, "外出時間",
                outSummary(d0),
                outSummary(d1),
                outSummary(d2));

        return sb.toString();
    }

    private static void appendRow(
            StringBuilder sb,
            String label,
            String v1,
            String v2,
            String v3
    ) {
        sb.append("| ")
                .append(label).append(" | ")
                .append(safe(v1)).append(" | ")
                .append(safe(v2)).append(" | ")
                .append(safe(v3)).append(" |\n");
    }

    private static String activityLevel(GroupDayReport r) {
        if (r == null) return "—";
        int motion = nvl(r.getMotionInHomeCount());
        int out = nvl(r.getOutTime());
        float total = out * 0.4f + motion;
        return total < 374 ? "不足" : "正常";
    }

    private static String sleepSummary(GroupDayReport r) {
        if (r == null || r.getSleepMainTime() == null) return "—";

        float hours = r.getSleepMainTime() / 60f;
        int q = nvl(r.getSleepMainQuality());

        String quality;
        if (q >= 85) quality = "睡眠質素良好";
        else if (q >= 51) quality = "睡眠質素正常";
        else quality = "睡眠質素差";

        return "約" + round1(hours) + "小時，" + quality;
    }

    private static String nightToiletSummary(GroupDayReport r) {
        if (r == null) return "—";

        int wake = nvl(r.getSleepWakeCount());
        int toilet = nvl(r.getSleepToiletCount());
        int light = nvl(r.getSleepToiletLightCount());

        if (wake == 0 && toilet == 0) {
            return "未见夜间如厕";
        }

        StringBuilder sb = new StringBuilder();
        sb.append(wake).append("次醒來，去了")
                .append(toilet).append("次洗手間");

        if (toilet > 0) {
            sb.append(light > 0 ? "，有開燈" : "，沒有開燈（需注意跌倒風險）");
        }
        return sb.toString();
    }

    private static String mealSummary(GroupDayReport r) {
        if (r == null || r.getDayCookMark() == null) return "—";
        int m = r.getDayCookMark();
        return "早餐" + yesNo((m & 1) != 0) +
                "，午餐" + yesNo((m & 2) != 0) +
                "，晚餐" + yesNo((m & 4) != 0);
    }

    private static String napSummary(GroupDayReport r) {
        if (r == null || r.getSleepNapTime() == null || r.getSleepNapTime() == 0) {
            return "没有";
        }
        return "約" + round1(r.getSleepNapTime() / 60f) + "小時";
    }

    private static String dayHabitSummary(GroupDayReport r) {
        if (r == null) return "—";
        int toilet = nvl(r.getToiletUseCount());
        int shower = nvl(r.getShowerCount());
        return "洗手間使用" + toilet + "次，" + (shower > 0 ? "有洗澡" : "未洗澡");
    }

    private static String outSummary(GroupDayReport r) {
        if (r == null || r.getOutCount() == null || r.getOutCount() == 0) {
            return "没有外出";
        }
        return "約" + round1(r.getOutCount() / 60f) + "小時";
    }

    private static String safe(String v) {
        return (v == null || v.trim().isEmpty()) ? "—" : v;
    }

    private static int nvl(Integer v) {
        return v == null ? 0 : v;
    }

    private static String yesNo(boolean v) {
        return v ? "有外出或煮食" : "无外出或煮食";
    }

    private static String round1(float v) {
        return String.format(Locale.US, "%.1f", v);
    }

    private static String getActivityLocationSafe(GroupDayReport r) {
        if (r == null) return "—";
        String loc = getActivityLocation(r);
        return loc == null || loc.isEmpty() ? "—" : loc;
    }

    private static @NotNull String getActivityLocation(GroupDayReport report) {
        String activityLocation = "";
        int activityLocationTime = 0;

        if (report.getKitchenCount() != null && report.getKitchenCount() >= activityLocationTime) {
            activityLocationTime = report.getKitchenCount();
            activityLocation = "厨房";
        }
        if (report.getToiletCount() != null && report.getToiletCount() >= activityLocationTime) {
            activityLocationTime = report.getToiletCount();
            activityLocation = "洗手间";
        }
        if (report.getLivingCount() != null && report.getLivingCount() >= activityLocationTime) {
            activityLocationTime = report.getLivingCount();
            activityLocation = "客厅";
        }
        if (report.getBedCount() != null && report.getBedCount() >= activityLocationTime) {
            activityLocationTime = report.getBedCount();
            activityLocation = "卧室";
        }
        return activityLocation;
    }

}