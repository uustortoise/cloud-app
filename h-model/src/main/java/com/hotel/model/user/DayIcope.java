package com.hotel.model.user;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.hotel.common.utils.CommonUtils;
import com.hotel.common.utils.JsonUtils;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.jetbrains.annotations.NotNull;

import java.util.Date;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
@TableName(value = "group_day_icope", keepGlobalPrefix = true)
public class DayIcope {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer groupId;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ssXXX", timezone = "Asia/Shanghai")
    private Date time;
    private Integer vision;
    private Integer ad8;
    private Integer sppb;
    private Integer mna;
    private Integer gds15;
    private Integer hearing;

    public static DayIcope fromMap(Map<String, Object> map) {
        if (map == null || map.isEmpty()) {
            return null;
        }
        DayIcope dto = new DayIcope();
        dto.setId(toInteger(map.get("id")));
        dto.setGroupId(toInteger(map.get("group_id")));
        if (map.get("time") != null) {
            dto.setTime((Date) map.get("time"));
        }
        dto.setVision(toInteger(map.get("vision")));
        dto.setAd8(toInteger(map.get("ad8")));
        dto.setSppb(toInteger(map.get("sppb")));
        dto.setMna(toInteger(map.get("mna")));
        dto.setGds15(toInteger(map.get("gds15")));
        dto.setHearing(toInteger(map.get("hearing")));
        return dto;
    }

    private static Integer toInteger(Object value) {
        if (value == null) return null;
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        try {
            return Integer.parseInt(value.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @NotNull
    public JSONObject toDayIcopeScoreJSONObject(Date date) {
        int[] summaryTotal = new int[3];  //高风险，需关注，良好
        JSONObject summary = new JSONObject();
        summary.put("updateAt", JsonUtils.toJsonNode(date.getTime()));
        //视力
        Integer vision = getVision();
        if (vision == null) {
            vision = 2;
        } else {
            if (vision >= 11) {
                vision = 2;
            } else if (vision >= 7) {
                vision = 1;
            } else {
                vision = 0;
            }
        }
        summaryTotal[vision] += 1;
        summary.put("vision", vision);
        //AD8认知
        Integer ad8 = getAd8();
        if (ad8 == null) {
            ad8 = 2;
        } else {
            if (ad8 >= 11) {
                ad8 = 2;
            } else if (ad8 >= 7) {
                ad8 = 1;
            } else {
                ad8 = 0;
            }
        }
        summaryTotal[ad8] += 1;
        summary.put("ad8", ad8);
        //SPPB活动
        Integer sppb = getSppb();
        if (sppb == null) {
            sppb = 2;
        } else {
            if (sppb >= 8) {
                sppb = 2;
            } else if (sppb >= 6) {
                sppb = 1;
            } else {
                sppb = 0;
            }
        }
        summaryTotal[sppb] += 1;
        summary.put("sppb", sppb);
        //MNA营养
        Integer mna = getMna();
        if (mna == null) {
            mna = 2;
        } else {
            if (mna >= 8) {
                mna = 2;
            } else if (mna >= 6) {
                mna = 1;
            } else {
                mna = 0;
            }
        }
        summaryTotal[mna] += 1;
        summary.put("mna", mna);
        //GDS15心理
        Integer gds15 = getGds15();
        if (gds15 == null) {
            gds15 = 2;
        } else {
            if (gds15 >= 8) {
                gds15 = 2;
            } else if (gds15 >= 6) {
                gds15 = 1;
            } else {
                gds15 = 0;
            }
        }
        summaryTotal[gds15] += 1;
        summary.put("gds15", gds15);
        //听力
        Integer hearing = getHearing();
        if (hearing == null) {
            hearing = 2;
        } else {
            if (hearing >= 8) {
                hearing = 2;
            } else if (hearing >= 4) {
                hearing = 1;
            } else {
                hearing = 0;
            }
        }
        summaryTotal[hearing] += 1;
        summary.put("hearing", hearing);
        //总分
        if (summaryTotal[2] >= 3 && summaryTotal[1] + summaryTotal[2] >= 6) {
            summary.put("total", 2);
        } else if (summaryTotal[0] <= 1) {
            summary.put("total", 1);
        } else {
            summary.put("total", 0);
        }
        return summary;
    }

    @NotNull
    public JSONObject toDayIcopeScoreJSONObject2(Date date) {
        JSONObject summary = new JSONObject();
        summary.put("updateAt", JsonUtils.toJsonNode(date.getTime()));
        //视力
        Integer vision = getVision();
        if (vision != null) {
            vision = CommonUtils.linearInt(vision, 0, 12, 0, 100);
        } else {
            vision = 0;
        }
        summary.put("vision", vision);
        //AD8认知
        Integer ad8 = getAd8();
        if (ad8 != null) {
            ad8 = CommonUtils.linearInt(ad8, 0, 12, 0, 100);
        } else {
            ad8 = 0;
        }
        summary.put("ad8", ad8);
        //SPPB活动
        Integer sppb = getSppb();
        if (sppb != null) {
            sppb = CommonUtils.linearInt(sppb, 0, 9, 0, 100);
        } else {
            sppb = 0;
        }
        summary.put("sppb", sppb);
        //MNA营养
        Integer mna = getMna();
        if (mna != null) {
            mna = CommonUtils.linearInt(mna, 0, 9, 0, 100);
        } else {
            mna = 0;
        }
        summary.put("mna", mna);
        //GDS15心理
        Integer gds15 = getGds15();
        if (gds15 != null) {
            gds15 = CommonUtils.linearInt(gds15, 0, 9, 0, 100);
        } else {
            gds15 = 0;
        }
        summary.put("gds15", gds15);
        //听力
        Integer hearing = getHearing();
        if (hearing != null) {
            hearing = CommonUtils.linearInt(hearing, 0, 9, 0, 100);
        } else {
            hearing = 0;
        }
        summary.put("hearing", hearing);
        //总分
        summary.put("total", (int) ((vision + ad8 + sppb + mna + gds15 + hearing) / 6f));
        return summary;
    }

}
