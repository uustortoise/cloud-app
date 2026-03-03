package com.hotel.manage.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.Survey;
import com.hotel.model.user.SurveySummary;

public interface SurveySummaryService extends IService<SurveySummary> {
    SurveySummary getSummaryByUserId(Integer userId);
}
