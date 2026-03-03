package com.hotel.manage.user.service;

import com.hotel.model.response.result.ResponseResult;

import java.util.Date;

public interface ReportService {

    ResponseResult<Object> getReport(Integer groupId, Date date);

    ResponseResult<Object> getMoldRisk(Integer groupId, Date time);
}
