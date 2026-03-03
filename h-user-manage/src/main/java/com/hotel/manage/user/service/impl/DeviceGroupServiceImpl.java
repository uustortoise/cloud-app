package com.hotel.manage.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.hotel.manage.user.dao.mapper.DeviceGroupMapper;
import com.hotel.manage.user.service.DeviceGroupService;
import com.hotel.model.response.code.CommonCode;
import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.DeviceGroup;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
@Slf4j
public class DeviceGroupServiceImpl extends ServiceImpl<DeviceGroupMapper, DeviceGroup>
        implements DeviceGroupService {

    @Override
    public ResponseResult<QueryResult<DeviceGroup>> queryList(Integer pageNum, Integer size, DeviceGroup data) {
        QueryResult<DeviceGroup> queryResult = new QueryResult<>();
        QueryWrapper<DeviceGroup> queryWrapper;

        if (data == null) {
            queryWrapper = Wrappers.emptyWrapper();
        } else {
            queryWrapper = Wrappers.query();
            if (data.getId() != null) {
                queryWrapper.eq("id", data.getId());
            }
            if (data.getName() != null) {
                queryWrapper.like("name", data.getName());
            }
            if (data.getDescription() != null) {
                queryWrapper.like("description", data.getDescription());
            }
        }
        if (size <= 0) {
            List<DeviceGroup> list = baseMapper.selectList(queryWrapper);
            queryResult.setTotal(list.size());
            queryResult.setDataList(list);
        } else {
            try (Page<DeviceGroup> page = PageHelper.startPage(pageNum, size)) {
                List<DeviceGroup> list = baseMapper.selectList(queryWrapper);
                queryResult.setTotal(page.getTotal());
                queryResult.setDataList(list);
            }
        }
        return new ResponseResult<>(CommonCode.SUCCESS, queryResult);
    }

    @Override
    public ResponseResult<Object> addDeviceGroup(DeviceGroup deviceGroup) {
        deviceGroup.setId(null);
        deviceGroup.setCreateDate(new Date());
        if (baseMapper.insert(deviceGroup) > 0) {
            return new ResponseResult<>(CommonCode.SUCCESS, deviceGroup);
        }
        return new ResponseResult<>(CommonCode.FAIL);
    }

    @Override
    public ResponseResult<Object> updateDeviceGroup(DeviceGroup deviceGroup) {
        UpdateWrapper<DeviceGroup> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", deviceGroup.getId());
        if (deviceGroup.getName() != null) {
            updateWrapper.set("name", deviceGroup.getName());
        }
        if (deviceGroup.getDescription() != null) {
            updateWrapper.set("description", deviceGroup.getName());
        }
        if (deviceGroup.getConfig() != null) {
            updateWrapper.set("config", deviceGroup.getConfig());
        }
        if (baseMapper.update(updateWrapper) > 0) {
            return new ResponseResult<>(CommonCode.SUCCESS, deviceGroup);
        }
        return new ResponseResult<>(CommonCode.FAIL);
    }

    @Override
    public int deleteDeviceGroup(Integer id) {
        return baseMapper.deleteById(id);
    }

}
