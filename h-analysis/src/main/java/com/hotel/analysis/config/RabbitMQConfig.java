package com.hotel.analysis.config;

import com.hotel.common.constants.MQConstants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.rabbit.config.RetryInterceptorBuilder;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.retry.RepublishMessageRecoverer;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Slf4j
@EnableRabbit
@ConditionalOnClass({ConnectionFactory.class, SimpleRabbitListenerContainerFactory.class})
public class RabbitMQConfig {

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
            log.error("ReturnsCallbackStart\n{} body:{}\nReturnsCallbackEnd", message, message.getBody());
        });
        return rabbitTemplate;
    }

    @Bean
    public DirectExchange deadExchange() {
        return ExchangeBuilder.directExchange(MQConstants.Exchange.EX_REPORT_MESSAGE_DEAD).build();
    }

    @Bean
    public Queue deadQueue() {
        return QueueBuilder.durable(MQConstants.Queue.Q_REPORT_MESSAGE_DEAD).build();
    }

    @Bean
    public Binding deadBind(Queue deadQueue, DirectExchange deadExchange) {
        return BindingBuilder.bind(deadQueue).to(deadExchange).with(MQConstants.RoutingKey.RK_REPORT_MESSAGE_DEAD);
    }

    // 创建交换机
    @Bean
    public DirectExchange directExchange() {
        return ExchangeBuilder.directExchange(MQConstants.Exchange.EX_REPORT_MESSAGE).durable(true).build();
    }

    // 创建队列
    @Bean
    public Queue NXTQueueFirst() {
        return QueueBuilder.durable(MQConstants.Queue.Q_REPORT_MESSAGE)
                .deadLetterExchange(MQConstants.Exchange.EX_REPORT_MESSAGE_DEAD)
                .deadLetterRoutingKey(MQConstants.RoutingKey.RK_REPORT_MESSAGE_DEAD)
                .build();
    }

    // 将队列绑定到交换机上
    @Bean
    public Binding binding(Queue NXTQueueFirst, DirectExchange directExchange) {
        return BindingBuilder.bind(NXTQueueFirst).to(directExchange).with(MQConstants.RoutingKey.RK_REPORT_MESSAGE);
    }

    @Bean
    public SimpleRabbitListenerContainerFactory reportRabbitListenerContainerFactory(
            ConnectionFactory connectionFactory,
            RabbitTemplate rabbitTemplate) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);

        // 设置重试 + 自定义恢复器
        factory.setAdviceChain(RetryInterceptorBuilder.stateless()
                .maxAttempts(3) // 重试3次
                .backOffOptions(15000, 2.0, 60000)
                .recoverer(new RepublishMessageRecoverer(
                        rabbitTemplate,
                        MQConstants.Exchange.EX_REPORT_MESSAGE_DEAD,    // 死信交换机
                        MQConstants.RoutingKey.RK_REPORT_MESSAGE_DEAD  // 死信路由key
                ))
                .build());

        return factory;
    }

//    //---------------------------- batch 批量
//    @Bean("batchQueueRabbitListenerContainerFactory")
//    public SimpleRabbitListenerContainerFactory batchQueueRabbitListenerContainerFactory(ConnectionFactory
//                                                                                                 connectionFactory) {
//        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
//        factory.setConnectionFactory(connectionFactory);
//        //设置批量
//        factory.setBatchListener(true);
//        factory.setConsumerBatchEnabled(true);
//        //批量处理数量
//        factory.setBatchSize(1);
//        factory.setAcknowledgeMode(AcknowledgeMode.MANUAL);
//        return factory;
//    }

    @Bean
    public DirectExchange notificationDeadExchange() {
        return ExchangeBuilder.directExchange(MQConstants.Exchange.EX_NOTIFICATION_MESSAGE_DEAD)
                .durable(true)
                .build();
    }

    @Bean
    public Queue notificationDeadQueue() {
        return QueueBuilder.durable(MQConstants.Queue.Q_NOTIFICATION_MESSAGE_DEAD)
                .build();
    }

    @Bean
    public Binding notificationDeadBinding(Queue notificationDeadQueue, DirectExchange notificationDeadExchange) {
        return BindingBuilder.bind(notificationDeadQueue)
                .to(notificationDeadExchange)
                .with(MQConstants.RoutingKey.RK_NOTIFICATION_MESSAGE_DEAD);
    }

    @Bean
    public DirectExchange notificationExchange() {
        return ExchangeBuilder.directExchange(MQConstants.Exchange.EX_NOTIFICATION_MESSAGE)
                .durable(true)
                .build();
    }

    @Bean
    public Queue notificationQueue() {
        return QueueBuilder.durable(MQConstants.Queue.Q_NOTIFICATION_MESSAGE)
                .build();
    }

    @Bean
    public Binding notificationBinding(Queue notificationQueue, DirectExchange notificationExchange) {
        return BindingBuilder.bind(notificationQueue)
                .to(notificationExchange)
                .with(MQConstants.RoutingKey.RK_NOTIFICATION_MESSAGE);
    }

    @Bean
    public SimpleRabbitListenerContainerFactory notificationRabbitListenerContainerFactory(
            ConnectionFactory connectionFactory,
            RabbitTemplate rabbitTemplate) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);

        // 设置重试 + 自定义恢复器
        factory.setAdviceChain(RetryInterceptorBuilder.stateless()
                .maxAttempts(3) // 重试3次
                .backOffOptions(15000, 2.0, 60000)
                .recoverer(new RepublishMessageRecoverer(
                        rabbitTemplate,
                        MQConstants.Exchange.EX_NOTIFICATION_MESSAGE_DEAD,
                        MQConstants.RoutingKey.RK_NOTIFICATION_MESSAGE_DEAD
                ))
                .build());

        return factory;
    }

}

