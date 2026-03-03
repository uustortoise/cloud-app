package com.hotel.common.utils;

import java.util.*;
import java.util.stream.Collectors;

public class DiseaseTextHelper {

    public static final Map<Integer, String> DISEASE_MAP = new HashMap<Integer, String>() {{
        put(0, "血压高");
        put(1, "血脂高");
        put(2, "糖尿病");
        put(3, "心脏病");
        put(4, "中风");
        put(5, "认知障碍症");
        put(6, "帕金森症");
        put(7, "慢阻性肺病");
        put(8, "肾衰竭");
        put(9, "精神科疾病");
        put(10, "癌症");
        put(11, "半年内有跌倒史");
        put(12, "骨科退行性病变");
        put(13, "右膝关节置换");
        put(14, "膝痛");
        put(15, "胆囊炎");
        put(16, "克罗恩病");
        put(17, "胃溃疡或胃炎");
    }};

    public static String buildDiseaseSummary(List<Integer> diseaseIds) {
        if (diseaseIds == null || diseaseIds.isEmpty()) {
            return null;
        }

        Set<String> names = diseaseIds.stream()
                .map(DISEASE_MAP::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        if (names.isEmpty()) return null;

        List<String> result = new ArrayList<>();

        addGroup(result, names,
                "心血管及代谢疾病",
                "血压高", "血脂高", "糖尿病", "心脏病", "中风");

        addGroup(result, names,
                "神经或认知相关疾病",
                "认知障碍症", "帕金森症", "精神科疾病");

        addGroup(result, names,
                "内科慢性疾病",
                "慢阻性肺病", "肾衰竭");

        addGroup(result, names,
                "行动或骨科相关问题",
                "半年内有跌倒史", "骨科退行性病变", "右膝关节置换", "膝痛");

        addGroup(result, names,
                "消化系统或其他疾病",
                "胆囊炎", "克罗恩病", "胃溃疡或胃炎", "癌症");

        return String.join("；", result);
    }

    private static void addGroup(
            List<String> result,
            Set<String> names,
            String groupName,
            String... keys
    ) {
        List<String> hit = new ArrayList<>();
        for (String k : keys) {
            if (names.contains(k)) {
                hit.add(k);
            }
        }
        if (!hit.isEmpty()) {
            result.add(groupName + "（" + String.join("、", hit) + "）");
        }
    }

}
