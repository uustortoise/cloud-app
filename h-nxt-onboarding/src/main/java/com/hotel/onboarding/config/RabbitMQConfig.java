package com.hotel.onboarding.config;

import com.hotel.common.constants.MQConstants;
import com.hotel.model.nxt.RawDataMessage;
import com.hotel.onboarding.service.RawDataMessageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Base64;
import java.util.Date;

@Configuration
@Slf4j
@EnableRabbit
@ConditionalOnClass({ConnectionFactory.class, SimpleRabbitListenerContainerFactory.class})
public class RabbitMQConfig {

    @Value("${rabbit.batch.num:100}")
    private int batchNum;
    @Autowired
    private RawDataMessageService rawDataMessageService;

    @Bean
    public RabbitAdmin rabbitAdmin(ConnectionFactory connectionFactory) {
        RabbitAdmin rabbitAdmin = new RabbitAdmin(connectionFactory);
        rabbitAdmin.setAutoStartup(true);
        return rabbitAdmin;
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMandatory(true);
        rabbitTemplate.setConfirmCallback((correlationData, ack, cause) -> {
            String msgld = null;
            if (correlationData != null) {
                msgld = correlationData.getId();
            }
            if (ack) {
                log.debug("ack，消息投递到exchange成功，msgId:{}", msgld);
            } else {
                log.error("ack，消息投递exchange失败，msgId：{}，原因{}", msgld, cause);
            }
        });
        rabbitTemplate.setReturnsCallback(returnedMessage -> {
            Message message = returnedMessage.getMessage();
            Date date = message.getMessageProperties().getHeader("timestamp");
            try {
                RawDataMessage rawDataMessage = new RawDataMessage();
                rawDataMessage.setTime(date);
                rawDataMessage.setData(message.getBody());
                rawDataMessageService.save(rawDataMessage);
            } catch (Exception e) {
                log.error("RawDataMessage save error", e);
            }
            Base64.Encoder base64Encoder = Base64.getEncoder();
            log.error("ReturnsCallbackStart\n{} time:{} body:{}\nReturnsCallbackEnd", message, date.getTime()
                    , new String(base64Encoder.encode(message.getBody())));
        });
        return rabbitTemplate;
    }

    @Bean
    public Exchange deadExchange() {
        return ExchangeBuilder.directExchange(MQConstants.Exchange.EX_NXT_BOARDING_MESSAGE_DEAD).build();
    }

    @Bean
    public Queue deadQueue() {
        return QueueBuilder.durable(MQConstants.Queue.Q_NXT_BOARDING_MESSAGE_DEAD).build();
    }

    @Bean
    public Binding deadBind(Queue deadQueue, DirectExchange deadExchange) {
        return BindingBuilder.bind(deadQueue).to(deadExchange).with(MQConstants.RoutingKey.RK_NXT_BOARDING_MESSAGE_DEAD);
    }

    // 创建交换机
    @Bean
    public DirectExchange directExchange() {
        return ExchangeBuilder.directExchange(MQConstants.Exchange.EX_NXT_BOARDING_MESSAGE).durable(true).build();
    }

    // 创建队列
    @Bean
    public Queue NXTQueueFirst() {
        return QueueBuilder.durable(MQConstants.Queue.Q_NXT_BOARDING_MESSAGE)
                .deadLetterExchange(MQConstants.Exchange.EX_NXT_BOARDING_MESSAGE_DEAD)
                .deadLetterRoutingKey(MQConstants.RoutingKey.RK_NXT_BOARDING_MESSAGE_DEAD)
                .build();
    }

    // 将队列绑定到交换机上
    @Bean
    public Binding binding(Queue NXTQueueFirst, DirectExchange directExchange) {
        return BindingBuilder.bind(NXTQueueFirst).to(directExchange).with(MQConstants.RoutingKey.RK_NXT_BOARDING_MESSAGE);
    }

    //---------------------------- batch 批量
    @Bean("batchQueueRabbitListenerContainerFactory")
    public SimpleRabbitListenerContainerFactory batchQueueRabbitListenerContainerFactory(ConnectionFactory
                                                                                                 connectionFactory) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        //设置批量
        factory.setBatchListener(true);
        factory.setConsumerBatchEnabled(true);
        //批量处理数量
        factory.setBatchSize(batchNum);
        factory.setAcknowledgeMode(AcknowledgeMode.MANUAL);
        return factory;
    }

}

