package com.hotel.model.user;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hotel.common.MutablePair;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.HashMap;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class ReportSleep {
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    Date startTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    Date endTime;
    int sleepCycleCount;
    int wakeUpCount;
    int sleepAmbientQualityIndex;
    HashMap<Integer, MutablePair<Double, Integer>> sumData;
}
