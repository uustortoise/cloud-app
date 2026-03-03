package com.hotel.onboarding.service.impl;


import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotel.common.constants.MQConstants;
import com.hotel.model.nxt.RawDataMessage;
import com.hotel.onboarding.dao.mapper.RawDataMessageMapper;
import com.hotel.onboarding.service.RawDataMessageService;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
@EnableScheduling
public class RawDataMessageServiceImpl extends ServiceImpl<RawDataMessageMapper, RawDataMessage> implements RawDataMessageService {

    @Lazy
    @Autowired
    private AmqpTemplate amqpTemplate;
    @Autowired(required = false)
    private RedissonClient redisson;

    @Override
    @Scheduled(initialDelay = 5000, fixedDelay = 300000)
    @Transactional(rollbackFor = Exception.class)
    public void dealRawDataMessage() {
        RLock lock = redisson.getLock("DealRawDataMessage");
        try {
            boolean res = lock.tryLock(2, 10, TimeUnit.MINUTES);  //最多等待2分钟，持有10分钟的锁
            if (res) {
                List<RawDataMessage> list = list();
                if (list != null && !list.isEmpty()) {
                    log.info("DealRawDataMessage Start,messageCount:{}", list.size());
                    for (RawDataMessage rawDataMessage : list) {
                        amqpTemplate.convertAndSend(MQConstants.Queue.Q_NXT_BOARDING_MESSAGE, rawDataMessage.getData(), message -> {
                            message.getMessageProperties()
                                    .setHeader("timestamp", rawDataMessage.getTime());
                            return message;
                        });
                    }
                    removeByIds(list);
                    log.info("DealRawDataMessage End");
                }
            }
        } catch (Exception e) {
            log.error("DealRawDataMessage Error", e);
        } finally {
            lock.unlock();
        }
    }

}
