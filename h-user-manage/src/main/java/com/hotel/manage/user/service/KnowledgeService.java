package com.hotel.manage.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotel.model.user.Knowledge;
import com.hotel.model.user.SurveySummary;

import java.util.List;

public interface KnowledgeService extends IService<Knowledge> {

    List<Knowledge> getKnowledgeList();

    boolean updateKnowledge(Knowledge knowledge);
}
