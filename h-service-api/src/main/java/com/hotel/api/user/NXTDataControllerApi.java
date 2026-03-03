package com.hotel.api.user;

import com.hotel.model.nxt.RawData;
import com.hotel.model.nxt.RawDataMessage;
import com.hotel.model.nxt.RawDataSearch;
import com.hotel.model.response.query.QueryResult;
import com.hotel.model.response.result.ResponseResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.Min;
import java.io.UnsupportedEncodingException;

@Api(tags = "NXT数据处理服务")
public interface NXTDataControllerApi {

    @ApiOperation("查询列表")
    ResponseResult<QueryResult<RawData>> listRawData(@RequestParam(value = "page", required = false, defaultValue = "1") @Min(value = 1) Integer pageNum,
                                                     @RequestParam(value = "size", required = false, defaultValue = "10") @Min(value = -1) Integer size,
                                                     @RequestHeader(required = false) RawDataSearch data);

    @ApiOperation("查询列表")
    ResponseResult<QueryResult<RawDataMessage>> listRawDataMessage(@RequestParam(value = "page", required = false, defaultValue = "1") @Min(value = 1) Integer pageNum,
                                                                   @RequestParam(value = "size", required = false, defaultValue = "-1") @Min(value = -1) Integer size,
                                                                   @RequestHeader(required = false) RawDataMessage data);

    @ApiOperation("导出列表到Excel")
    ResponseEntity<StreamingResponseBody> exportRawDataToExcel(@RequestHeader RawDataSearch data) throws UnsupportedEncodingException;
}
