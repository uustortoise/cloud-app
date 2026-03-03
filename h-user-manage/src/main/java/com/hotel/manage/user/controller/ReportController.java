package com.hotel.manage.user.controller;

import com.ctc.wstx.util.DataUtil;
import com.hotel.api.user.ReportControllerApi;
import com.hotel.common.utils.TimeUtils;
import com.hotel.manage.user.service.ReportService;
import com.hotel.model.response.code.CommonCode;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.GroupConfig;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.Calendar;
import java.util.Date;

@Slf4j
@RestController
public class ReportController implements ReportControllerApi {

    @Autowired
    ReportService reportService;

    @Override
    @GetMapping("/reports/{groupId}/{date}")
    public ResponseResult<Object> getReports(@PathVariable("groupId") Integer groupId
            , @PathVariable("date") @DateTimeFormat(pattern = "yyyy-MM-dd") Date date) {
        log.info(">>>>>> 入参[获取报告信息] :  groupId = {} date = {}", groupId, date);
        if (groupId == null || date == null) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }
        if (!TimeUtils.isDateBefore(date, Calendar.getInstance().getTime())) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }
        return reportService.getReport(groupId, date);
    }

    @Override
    @GetMapping("/moldRisk/{groupId}/{date}")
    public ResponseResult<Object> getMoldRisk(@PathVariable("groupId") Integer groupId, @PathVariable(value = "date", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd-HH") Date date) {
        log.info(">>>>>> 入参[获取moldRisk信息] :  groupId = {} date = {}", groupId, date);
        if (groupId == null) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }
        Calendar calendar = Calendar.getInstance();
        if (date != null) {
            if (TimeUtils.isLessThanOrEqual(date, calendar.getTime())) {
                calendar.setTime(date);
            } else {
                return new ResponseResult<>(CommonCode.INVALID_PARAM);
            }
        }
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return reportService.getMoldRisk(groupId, calendar.getTime());
    }

}
