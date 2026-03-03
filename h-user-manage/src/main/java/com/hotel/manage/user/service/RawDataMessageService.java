package com.hotel.manage.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotel.model.nxt.RawData;
import com.hotel.model.nxt.RawDataMessage;
import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;

public interface RawDataMessageService extends IService<RawDataMessage> {
    ResponseResult<QueryResult<RawDataMessage>> queryList(Integer pageNum, Integer size, RawDataMessage rawDataMessage);

    ResponseResult<Object> deleteRawDataMessage(RawDataMessage rawDataMessage);
}
