package com.hotel.onboarding.listener;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hotel.common.constants.MQConstants;
import com.hotel.model.nxt.RawData;
import com.hotel.model.nxt.RawDataMessage;
import com.hotel.onboarding.common.utils.DTRawUnpack;
import com.hotel.onboarding.service.DeviceService;
import com.hotel.onboarding.service.RawDataMessageService;
import com.hotel.onboarding.service.RawDataService;
import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Base64;
import java.util.Date;
import java.util.List;

@Component
@Slf4j
@TableName
public class NxtBoardingListener {

    @Autowired
    private DeviceService deviceService;
    @Autowired
    private RawDataService rawDataService;
    @Autowired
    private RawDataMessageService rawDataMessageService;

    @RabbitListener(queues = MQConstants.Queue.Q_NXT_BOARDING_MESSAGE_DEAD, ackMode = "MANUAL")
    public void handleDeadMessage(Channel channel, Message message) throws Exception {
        Date date = message.getMessageProperties()
                .getHeader("timestamp");
        try {
            RawDataMessage rawDataMessage = new RawDataMessage();
            rawDataMessage.setTime(date);
            rawDataMessage.setData(message.getBody());
            rawDataMessageService.save(rawDataMessage);
        } catch (Exception e) {
            log.error("RawDataMessage save error", e);
        }
        Base64.Encoder base64Encoder = Base64.getEncoder();
        log.error("DeadMessageStart\n{} time:{} body:{}\nDeadMessageEnd", message, date.getTime()
                , new String(base64Encoder.encode(message.getBody())));
        channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
    }

    @RabbitListener(queues = MQConstants.Queue.Q_NXT_BOARDING_MESSAGE, containerFactory = "batchQueueRabbitListenerContainerFactory")
    public void handleMessage(List<Message> messages, Channel channel) throws Exception {
        ArrayList<RawData> rawDataList = new ArrayList<>();
        for (Message message : messages) {
            List<RawData> list = DTRawUnpack.unpack(message.getMessageProperties()
                    .getHeader("timestamp"), message.getBody());
            if (list != null && !list.isEmpty()) {
                deviceService.addDeviceIfNotExist(list.get(0).getDeviceId());
                rawDataList.addAll(list);
            }
            channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
        }
        try {
            if (!rawDataList.isEmpty()) {
                rawDataService.saveAll(rawDataList, 1000);
            }
        } catch (Exception e) {
            log.error("RawDataMessage save error", e);
            if (!rawDataList.isEmpty()) {
                int size = rawDataList.size();
                int count = 0;
                for (RawData rawData : rawDataList) {
                    try {
                        if (rawDataService.insertSelective(rawData) > 0) {
                            count++;
                        }
                    } catch (Exception e1) {
                        log.error("RawDataMessage save single error,rawData = {}", rawData, e1);
                    }
                }
                log.info("RawDataMessage save single size={},saveCount = {}", size, count);
            }
        }
        log.info("{}-接收到消息条数:{}", Thread.currentThread().getName(), messages.size());
    }

}
