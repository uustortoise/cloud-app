package com.hotel.manage.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotel.manage.user.dao.mapper.KnowledgeMapper;
import com.hotel.manage.user.service.KnowledgeService;
import com.hotel.model.user.Knowledge;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.util.TextUtils;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class KnowlegeServiceImpl extends ServiceImpl<KnowledgeMapper, Knowledge> implements KnowledgeService {

    @Override
    public List<Knowledge> getKnowledgeList() {
        LambdaQueryWrapper<Knowledge> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.select(Knowledge::getId, Knowledge::getName, Knowledge::getSortIndex);
        queryWrapper.last("ORDER BY sort_index IS NULL, sort_index ASC, id ASC");
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public boolean updateKnowledge(Knowledge knowledge) {
        LambdaUpdateWrapper<Knowledge> queryWrapper = new LambdaUpdateWrapper<>();
        queryWrapper.eq(Knowledge::getId, knowledge.getId());
        if (!TextUtils.isBlank(knowledge.getName())) {
            queryWrapper.set(Knowledge::getName, knowledge.getName());
        }
        if (!TextUtils.isBlank(knowledge.getContent())) {
            queryWrapper.set(Knowledge::getContent, knowledge.getContent());
        }
        if (knowledge.getDiseaseId() != null) {
            queryWrapper.set(Knowledge::getDiseaseId, knowledge.getDiseaseId());
        }
        if (knowledge.getSortIndex() != null) {
            queryWrapper.set(Knowledge::getSortIndex, knowledge.getSortIndex());
        }
        int result = baseMapper.update(null, queryWrapper);
        return result > 0;
    }

}
