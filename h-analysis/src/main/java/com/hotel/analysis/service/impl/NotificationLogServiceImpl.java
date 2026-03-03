package com.hotel.analysis.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotel.analysis.dao.mapper.NotificationLogMapper;
import com.hotel.analysis.service.NotificationLogService;
import com.hotel.model.user.NotificationLog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class NotificationLogServiceImpl extends ServiceImpl<NotificationLogMapper, NotificationLog> implements NotificationLogService {

}
