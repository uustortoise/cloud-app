package com.hotel.manage.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.hotel.manage.user.dao.mapper.DeviceMapper;
import com.hotel.manage.user.service.DeviceService;
import com.hotel.model.response.code.CommonCode;
import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.Device;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class DeviceServiceImpl extends ServiceImpl<DeviceMapper, Device> implements DeviceService {

    @Override
    public ResponseResult<QueryResult<Device>> queryList(Integer pageNum, Integer size, Device data) {
        QueryResult<Device> queryResult = new QueryResult<>();
        QueryWrapper<Device> queryWrapper;
        if (data == null) {
            queryWrapper = Wrappers.emptyWrapper();
        } else {
            queryWrapper = Wrappers.query();
            if (data.getId() != null) {
                queryWrapper.eq("id", data.getId());
            }
            if (data.getDeviceId() != null) {
                queryWrapper.like("device_id", data.getDeviceId());
            }
        }
        if (size <= 0) {
            List<Device> list = baseMapper.selectList(queryWrapper);
            queryResult.setTotal(list.size());
            queryResult.setDataList(list);
        } else {
            try (Page<Device> page = PageHelper.startPage(pageNum, size)) {
                List<Device> list = baseMapper.selectList(queryWrapper);
                queryResult.setTotal(page.getTotal());
                queryResult.setDataList(list);
            }
        }
        return new ResponseResult<>(CommonCode.SUCCESS, queryResult);
    }

    @Override
    public List<Device> selectByDeviceGroupId(Integer groupId) {
        return baseMapper.selectByDeviceGroupId(groupId);
    }

}
