package com.hotel.manage.user.controller;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.hotel.api.user.DeviceControllerApi;
import com.hotel.common.exception.CustomException;
import com.hotel.manage.user.service.DeviceGroupDeviceService;
import com.hotel.manage.user.service.DeviceGroupService;
import com.hotel.manage.user.service.DeviceService;
import com.hotel.model.response.code.CommonCode;
import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.Device;
import com.hotel.model.user.DeviceGroup;
import com.hotel.model.user.DeviceGroupDevice;
import com.hotel.model.user.DeviceGroupInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestController
public class DeviceController implements DeviceControllerApi {

    @Autowired
    private DeviceService deviceService;
    @Autowired
    private DeviceGroupService deviceGroupService;
    @Autowired
    private DeviceGroupDeviceService deviceGroupDeviceService;

    @Override
    @GetMapping("/device/group/list")
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('device:groupList','nxtdata:list')")
    public ResponseResult<QueryResult<DeviceGroup>> listDeviceGroup(Integer pageNum, Integer size, DeviceGroup data) {
        log.info(">>>>>> 入参[查询设备分组列表] : pageNum = {}, size = {},  DeviceGroup = {}", pageNum, size, JSON.toJSONString(data));
        return deviceGroupService.queryList(pageNum, size, data);
    }

    @Override
    @GetMapping("/device/list")
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('device:list')")
    public ResponseResult<QueryResult<Device>> listDevice(Integer pageNum, Integer size, Device data) {
        log.info(">>>>>> 入参[查询设备列表] : pageNum = {}, size = {},  Device = {}", pageNum, size, JSON.toJSONString(data));
        return deviceService.queryList(pageNum, size, data);
    }

    @Override
    @PostMapping("/device/group")
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('device:groupAdd')")
    public ResponseResult<Object> addDeviceGroup(DeviceGroup data) {
        log.info(">>>>>> 入参[添加设备分组] :  DeviceGroup = {}", JSON.toJSONString(data));
        if (data == null || Strings.isBlank(data.getName()))
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        return deviceGroupService.addDeviceGroup(data);
    }

    @Override
    @PutMapping("/device/group/{deviceGroupId}")
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('device:groupUpdate')")
    public ResponseResult<Object> updateDeviceGroup(@PathVariable("deviceGroupId") Integer id,
                                                    @RequestBody DeviceGroup deviceGroup) {
        log.info(">>>>>> 入参[更新设备分组] :  DeviceGroup = {}", JSON.toJSONString(deviceGroup));
        if (deviceGroup == null || Strings.isBlank(deviceGroup.getName()))
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        deviceGroup.setId(id);
        return deviceGroupService.updateDeviceGroup(deviceGroup);
    }

    @Override
    @DeleteMapping("/device/group/{deviceGroupId}")
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('device:groupDelete')")
    @Transactional(rollbackFor = Exception.class)
    public ResponseResult<Object> deleteDeviceGroup(@PathVariable("deviceGroupId") Integer id) {
        log.info(">>>>>> 入参[删除设备分组] :  Id = {}", id);
        if (id == null)
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        if (deviceGroupService.deleteDeviceGroup(id) > 0) {
            deviceGroupDeviceService.deleteByGroupId(id);
            return new ResponseResult<>(CommonCode.SUCCESS);
        }
        throw new CustomException(CommonCode.FAIL);
    }

    @Override
    @PutMapping("/device/group/{deviceGroupId}/devices")
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('device:groupUpdate')")
    @Transactional(rollbackFor = Exception.class)
    public ResponseResult<Object> updateDeviceGroup(@PathVariable("deviceGroupId") Integer id, DeviceGroupInfo deviceGroupInfo) {
        log.info(">>>>>> 入参[更新设备分组设备] :  DeviceGroupInfo = {}", deviceGroupInfo);
        if (id == null) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }
        DeviceGroup deviceGroup = deviceGroupService.getById(id);
        if (deviceGroup == null)
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        List<Device> devices = null;
        if (deviceGroupInfo != null) {
            devices = deviceGroupInfo.getDevices();
        }
        if (devices == null || devices.isEmpty()) {     //直接清空
            deviceGroupDeviceService.deleteByGroupId(id);
            return new ResponseResult<>(CommonCode.SUCCESS);
        }
        List<DeviceGroupDevice> newDevices = new ArrayList<>();
        for (Device device : devices) {
            DeviceGroupDevice deviceGroupDevice = new DeviceGroupDevice();
            deviceGroupDevice.setGroupId(id);
            deviceGroupDevice.setDeviceId(device.getId());
            newDevices.add(deviceGroupDevice);
        }
        //获取设备分组设备
        List<DeviceGroupDevice> deviceGroupDeviceList = deviceGroupDeviceService.list(
                new QueryWrapper<DeviceGroupDevice>().eq("group_id", id)
        );
        if (deviceGroupDeviceList.isEmpty()) {
            deviceGroupDeviceService.saveBatch(newDevices);
            return new ResponseResult<>(CommonCode.SUCCESS);
        } else {
            Map<Integer, DeviceGroupDevice> old = deviceGroupDeviceList.stream().collect(Collectors.toMap(DeviceGroupDevice::getDeviceId, h -> h));
            ArrayList<DeviceGroupDevice> update = new ArrayList<>();
            ArrayList<DeviceGroupDevice> add = new ArrayList<>();

            for (DeviceGroupDevice deviceGroupDevice : newDevices) {
                DeviceGroupDevice o = old.remove(deviceGroupDevice.getDeviceId());
                if (o == null) {
                    add.add(deviceGroupDevice);
                } else {
                    o.setDeviceId(deviceGroupDevice.getDeviceId());
                    o.setGroupId(deviceGroupDevice.getGroupId());
                    update.add(o);
                }
            }

            if (!add.isEmpty())
                deviceGroupDeviceService.saveBatch(add);
            if (!update.isEmpty())
                deviceGroupDeviceService.saveOrUpdateBatch(add);
            Collection<DeviceGroupDevice> delete = old.values();
            if (!delete.isEmpty())
                deviceGroupDeviceService.removeBatchByIds(delete);
        }
        return new ResponseResult<>(CommonCode.SUCCESS);
    }

    @Override
    @GetMapping("/device/group/{deviceGroupId}/devices")
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('device:groupUpdate')")
    public ResponseResult<Object> getDeviceGroup(@PathVariable("deviceGroupId") Integer id) {
        log.info(">>>>>> 入参[获取设备分组设备] :  deviceGroupId = {}", id);
        if (id == null)
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        return new ResponseResult<>(CommonCode.SUCCESS, deviceService.selectByDeviceGroupId(id));
    }

}
