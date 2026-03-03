package com.hotel.model.dto;

import com.alibaba.fastjson.JSONObject;
import com.hotel.common.utils.CommonUtils;
import com.hotel.model.user.DayIcope;
import lombok.Data;
import org.jetbrains.annotations.NotNull;

@Data
public class IcopeRangeStat {

    private Double minVision;
    private Double maxVision;

    private Double minAd8;
    private Double maxAd8;

    private Double minSppb;
    private Double maxSppb;

    private Double minMna;
    private Double maxMna;

    private Double minGds15;
    private Double maxGds15;

    private Double minHearing;
    private Double maxHearing;

    @NotNull
    public JSONObject toDayIcopeRankJSONObject(@NotNull DayIcope dayIcope) {
        JSONObject rank = new JSONObject();
        //视力
        Integer vision = dayIcope.getVision();
        if (vision != null) {
            vision = CommonUtils.linearInt(vision, minVision, maxVision, 1, 99);
        } else {
            vision = 99;
        }
        rank.put("vision", vision);
        //AD8认知
        Integer ad8 = dayIcope.getAd8();
        if (ad8 != null) {
            ad8 = CommonUtils.linearInt(ad8, maxAd8, maxAd8, 1, 99);
        } else {
            ad8 = 99;
        }
        rank.put("ad8", ad8);
        //SPPB活动
        Integer sppb = dayIcope.getSppb();
        if (sppb != null) {
            sppb = CommonUtils.linearInt(sppb, minSppb, maxSppb, 1, 99);
        } else {
            sppb = 99;
        }
        rank.put("sppb", sppb);
        //MNA营养
        Integer mna = dayIcope.getMna();
        if (mna != null) {
            mna = CommonUtils.linearInt(mna, minMna, maxMna, 1, 99);
        } else {
            mna = 99;
        }
        rank.put("mna", mna);
        //GDS15心理
        Integer gds15 = dayIcope.getGds15();
        if (gds15 != null) {
            gds15 = CommonUtils.linearInt(gds15, minGds15, maxGds15, 1, 99);
        } else {
            gds15 = 99;
        }
        rank.put("gds15", gds15);
        //听力
        Integer hearing = dayIcope.getHearing();
        if (hearing != null) {
            hearing = CommonUtils.linearInt(hearing, minHearing, maxHearing, 1, 99);
        } else {
            hearing = 99;
        }
        rank.put("hearing", hearing);
        //总分
        rank.put("total", (int) ((vision + ad8 + sppb + mna + gds15 + hearing) / 6f));
        return rank;
    }

}