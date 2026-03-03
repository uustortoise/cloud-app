package com.hotel.manage.user.controller;

import com.alibaba.fastjson.JSON;
import com.hotel.api.user.KnowledgeControllerApi;
import com.hotel.manage.user.service.KnowledgeService;
import com.hotel.model.response.code.CommonCode;
import com.hotel.model.response.result.ResponseResult;
import com.hotel.model.user.Knowledge;
import lombok.extern.slf4j.Slf4j;
import org.apache.hc.core5.util.TextUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
public class KnowledgeController implements KnowledgeControllerApi {

    @Autowired
    private KnowledgeService knowledgeService;

    @Override
    @PostMapping("/knowledge/")
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('knowledge:add')")
    public ResponseResult<Object> add(@RequestBody Knowledge knowledge) {
        log.info(">>>>>> 入参[添加知识库] :  knowledge = {}", knowledge.getName());
        if (knowledge == null || TextUtils.isBlank(knowledge.getName())) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }
        if (knowledgeService.save(knowledge)) {
            return new ResponseResult<>(CommonCode.SUCCESS, knowledge);
        }
        return new ResponseResult<>(CommonCode.FAIL);
    }

    @Override
    @PutMapping("/knowledge/{id}")
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('knowledge:update')")
    public ResponseResult<Object> update(@PathVariable("id") Integer id, @RequestBody Knowledge knowledge) {
        log.info(">>>>>> 入参[更新知识库] : id = {}, knowledge = {}", id, knowledge.getName());
        if (id == null) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }
        Knowledge old = knowledgeService.getById(id);
        if (old == null) {
            return new ResponseResult<>(CommonCode.FAIL);
        }
        knowledge.setId(old.getId());
        if (knowledgeService.updateKnowledge(knowledge)) {
            return new ResponseResult<>(CommonCode.SUCCESS);
        }
        return new ResponseResult<>(CommonCode.FAIL);
    }

    @Override
    @DeleteMapping("/knowledge/{id}")
    @PreAuthorize("hasAnyRole('sys') || hasAnyAuthority('knowledge:delete')")
    public ResponseResult<Object> delete(@PathVariable("id") Integer id) {
        log.info(">>>>>> 入参[删除知识库] : id = {}", id);
        if (id == null) {
            return new ResponseResult<>(CommonCode.INVALID_PARAM);
        }
        if (knowledgeService.removeById(id)) {
            return new ResponseResult<>(CommonCode.SUCCESS);
        }
        return new ResponseResult<>(CommonCode.FAIL);
    }

}
