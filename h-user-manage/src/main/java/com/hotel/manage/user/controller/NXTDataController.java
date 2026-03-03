package com.hotel.manage.user.controller;

import ch.qos.logback.core.util.CloseUtil;
import cn.afterturn.easypoi.excel.ExcelExportUtil;
import cn.afterturn.easypoi.excel.entity.ExportParams;
import com.alibaba.fastjson.JSON;
import com.hotel.api.user.NXTDataControllerApi;
import com.hotel.manage.user.service.DeviceService;
import com.hotel.manage.user.service.RawDataMessageService;
import com.hotel.manage.user.service.RawDataService;
import com.hotel.model.nxt.RawData;
import com.hotel.model.nxt.RawDataMessage;
import com.hotel.model.nxt.RawDataSearch;
import com.hotel.model.response.code.CommonCode;
import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.Device;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Slf4j
@RestController
public class NXTDataController implements NXTDataControllerApi {

    @Autowired
    private RawDataService rawDataService;
    @Autowired
    private RawDataMessageService rawDataMessageService;
    @Autowired
    private DeviceService deviceService;

    @Override
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('nxtdata:list')")
    @GetMapping("/rawData/list")
    public ResponseResult<QueryResult<RawData>> listRawData(Integer pageNum, Integer size, RawDataSearch data) {
        log.info(">>>>>> 入参[查询RawData列表] : pageNum = {}, size = {},  RawDataSearch = {}", pageNum, size, JSON.toJSONString(data));
        if (data != null && data.getGroupId() != null) {
            List<Device> devices = deviceService.selectByDeviceGroupId(data.getGroupId());
            if (devices.isEmpty()) {
                QueryResult<RawData> queryResult = new QueryResult<>();
                queryResult.setTotal(0);
                queryResult.setDataList(new ArrayList<>());
                return new ResponseResult<>(CommonCode.SUCCESS, queryResult);
            }
            data.setDeviceList(devices);
        }
        return rawDataService.queryList(pageNum, size, data);
    }

    @Override
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('nxtdata:list')")
    @GetMapping("/rawDataMessage/list")
    public ResponseResult<QueryResult<RawDataMessage>> listRawDataMessage(Integer pageNum, Integer size, RawDataMessage data) {
        log.info(">>>>>> 入参[查询RawDataMessage列表] :  RawDataMessage = {}", JSON.toJSONString(data));
        return rawDataMessageService.queryList(pageNum, size, data);
    }

    @Override
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('nxtdata:list')")
    @GetMapping("/rawData/export")
    public ResponseEntity<StreamingResponseBody> exportRawDataToExcel(RawDataSearch data) throws UnsupportedEncodingException {
        log.info(">>>>>> 入参[导出RawData列表] :  RawDataSearch = {}", JSON.toJSONString(data));
        boolean isEmpty = false;
        if (data != null && data.getGroupId() != null) {
            List<Device> devices = deviceService.selectByDeviceGroupId(data.getGroupId());
            data.setDeviceList(devices);
            isEmpty = devices.isEmpty();
        }
        HttpHeaders headers = new HttpHeaders();
        headers.add("content-Type", "application/vnd.ms-excel");
        headers.add("Access-Control-Expose-Headers", "Content-Disposition");
        headers.add("Content-Disposition", "attachment;filename="
                + URLEncoder.encode("Export_" + new SimpleDateFormat("yyyy_MM_dd_HHmmss").format(new Date())
                + ".xlsx", "UTF-8"));
        boolean finalIsEmpty = isEmpty;
        StreamingResponseBody responseBody = outputStream -> {
            final Workbook[] workbook = {null};
            try {
                List<RawData> list = new ArrayList<>();
                workbook[0] = ExcelExportUtil.exportBigExcel(new ExportParams("", ""), RawData.class, list);
                if (!finalIsEmpty) {
                    rawDataService.selectByRawDataSearch(data, 200000, resultContext -> {
                        list.add(resultContext.getResultObject());
                        if (list.size() >= 1000) {
                            workbook[0] = ExcelExportUtil.exportBigExcel(new ExportParams("", ""), RawData.class, list);
                            list.clear();
                        }
                    });
                    if (!list.isEmpty()) {
                        workbook[0] = ExcelExportUtil.exportBigExcel(new ExportParams("", ""), RawData.class, list);
                    }
                    list.clear();
                }
            } catch (Exception e) {
                log.error(">>>>>> 错误[导出RawData列表]", e);
            } finally {
                ExcelExportUtil.closeExportBigExcel();
                if (workbook[0] != null) {
                    workbook[0].write(outputStream);
                }
                CloseUtil.closeQuietly(outputStream);
            }
        };
        return new ResponseEntity<>(responseBody, headers, HttpStatus.OK);
    }

//    public void exportRawDataToExcel(HttpServletResponse response, RawDataSearch data) {
//        log.info(">>>>>> 入参[导出RawData列表] :  RawDataSearch = {}", JSON.toJSONString(data));
//        EasyPoiExcelUtil.exportExcel(rawDataService.selectByRawDataSearch(data, 200000), "", ""
//                , RawData.class
//                , "Export_" + new SimpleDateFormat("yyyy_MM_dd_HHmmss").format(new Date()) + ".xlsx"
//                , response);
//    }

}
