package com.hotel.manage.user.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.hotel.manage.user.dao.mapper.RawDataMessageMapper;
import com.hotel.manage.user.service.RawDataMessageService;
import com.hotel.model.nxt.RawDataMessage;
import com.hotel.model.response.code.CommonCode;
import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class RawDataMessageServiceImpl extends ServiceImpl<RawDataMessageMapper, RawDataMessage> implements RawDataMessageService {

    @Override
    public ResponseResult<QueryResult<RawDataMessage>> queryList(Integer pageNum, Integer size, RawDataMessage rawDataMessage) {
        QueryResult<RawDataMessage> queryResult = new QueryResult<>();
        if (size <= 0) {
            List<RawDataMessage> list = list();
            queryResult.setTotal(list.size());
            queryResult.setDataList(list);
        } else {
            try (Page<RawDataMessage> page = PageHelper.startPage(pageNum, size)) {
                List<RawDataMessage> list = list();
                queryResult.setTotal(page.getTotal());
                queryResult.setDataList(list);
            }
        }
        return new ResponseResult<>(CommonCode.SUCCESS, queryResult);
    }

    @Override
    public ResponseResult<Object> deleteRawDataMessage(RawDataMessage rawDataMessage) {
        return new ResponseResult<>(CommonCode.FAIL);
    }

}
