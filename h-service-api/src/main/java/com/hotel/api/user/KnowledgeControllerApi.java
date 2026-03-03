package com.hotel.api.user;

import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.Knowledge;
import com.hotel.model.user.Role;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

@Api(tags = "知识库相关接口")
public interface KnowledgeControllerApi {

    @ApiOperation("添加知识库")
    ResponseResult<Object> add(@RequestBody Knowledge knowledge);

    @ApiOperation("更新知识库")
    ResponseResult<Object> update(@PathVariable("id") Integer id,
                                  @RequestBody Knowledge knowledge);

    @ApiOperation("删除知识库")
    ResponseResult<Object> delete(@PathVariable("id") Integer id);

}
