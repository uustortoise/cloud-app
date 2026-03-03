package com.hotel.manage.chat.context;

public class HealthDayFacts {

    // 稳定事实
    boolean male;
    boolean hasDiabetes;
    boolean hasHypertension;

    // 活动
    boolean lowActivity;
    String mainActivityLocation;

    // 睡眠
    int sleepMinutes;
    int sleepQuality;
    int sleepWakeCount;

    // 夜间
    int nightToiletCount;
    boolean toiletLightOn;

    // 饮食
    boolean breakfastCook;
    boolean lunchCook;
    boolean dinnerCook;

    // 日间
    int outMinutes;
    int napMinutes;
}
