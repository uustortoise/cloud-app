package com.hotel.manage.config;

import com.hotel.common.constants.MQConstants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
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
    public Queue ReportQueueFirst() {
        return QueueBuilder.durable(MQConstants.Queue.Q_REPORT_MESSAGE)
                .deadLetterExchange(MQConstants.Exchange.EX_REPORT_MESSAGE_DEAD)
                .deadLetterRoutingKey(MQConstants.RoutingKey.RK_REPORT_MESSAGE_DEAD)
                .build();
    }

    // 将队列绑定到交换机上
    @Bean
    public Binding binding(Queue ReportQueueFirst, DirectExchange directExchange) {
        return BindingBuilder.bind(ReportQueueFirst).to(directExchange).with(MQConstants.RoutingKey.RK_REPORT_MESSAGE);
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
    public DirectExchange chatDeadExchange() {
        return ExchangeBuilder
                .directExchange(MQConstants.Exchange.EX_CHAT_MESSAGE_DEAD)
                .durable(true)
                .build();
    }

    @Bean
    public Queue chatDeadQueue() {
        return QueueBuilder
                .durable(MQConstants.Queue.Q_CHAT_GENERATE_DEAD)
                .build();
    }

    @Bean
    public Binding chatDeadBinding(
            Queue chatDeadQueue,
            DirectExchange chatDeadExchange
    ) {
        return BindingBuilder
                .bind(chatDeadQueue)
                .to(chatDeadExchange)
                .with(MQConstants.RoutingKey.RK_CHAT_GENERATE_DEAD);
    }

    @Bean
    public DirectExchange chatExchange() {
        return ExchangeBuilder
                .directExchange(MQConstants.Exchange.EX_CHAT_MESSAGE)
                .durable(true)
                .build();
    }

    @Bean
    public Queue chatGenerateQueue() {
        return QueueBuilder
                .durable(MQConstants.Queue.Q_CHAT_GENERATE)
                .deadLetterExchange(MQConstants.Exchange.EX_CHAT_MESSAGE_DEAD)
                .deadLetterRoutingKey(MQConstants.RoutingKey.RK_CHAT_GENERATE_DEAD)
                .build();
    }

    @Bean
    public Binding chatGenerateBinding(
            Queue chatGenerateQueue,
            DirectExchange chatExchange
    ) {
        return BindingBuilder
                .bind(chatGenerateQueue)
                .to(chatExchange)
                .with(MQConstants.RoutingKey.RK_CHAT_GENERATE);
    }

    @Bean
    public DirectExchange chatSummaryExchange() {
        return ExchangeBuilder.directExchange(MQConstants.Exchange.EX_CHAT_SUMMARY).durable(true).build();
    }

    @Bean
    public DirectExchange chatSummaryDeadExchange() {
        return ExchangeBuilder.directExchange(MQConstants.Exchange.EX_CHAT_SUMMARY_DEAD).durable(true).build();
    }

    // Summary Queue
    @Bean
    public Queue chatSummaryQueue() {
        return QueueBuilder.durable(MQConstants.Queue.Q_CHAT_SUMMARY)
                .deadLetterExchange(MQConstants.Exchange.EX_CHAT_SUMMARY_DEAD)
                .deadLetterRoutingKey(MQConstants.RoutingKey.RK_CHAT_SUMMARY_DEAD)
                .build();
    }

    @Bean
    public Queue chatSummaryDeadQueue() {
        return QueueBuilder.durable(MQConstants.Queue.Q_CHAT_SUMMARY_DEAD).build();
    }

    @Bean
    public Binding chatSummaryBind() {
        return BindingBuilder.bind(chatSummaryQueue())
                .to(chatSummaryExchange())
                .with(MQConstants.RoutingKey.RK_CHAT_SUMMARY);
    }

    @Bean
    public Binding chatSummaryDeadBind() {
        return BindingBuilder.bind(chatSummaryDeadQueue())
                .to(chatSummaryDeadExchange())
                .with(MQConstants.RoutingKey.RK_CHAT_SUMMARY_DEAD);
    }

    @Bean("chatGenerateFactory")
    public SimpleRabbitListenerContainerFactory chatGenerateFactory(
            ConnectionFactory connectionFactory
    ) {
        SimpleRabbitListenerContainerFactory f = new SimpleRabbitListenerContainerFactory();
        f.setConnectionFactory(connectionFactory);
        f.setPrefetchCount(1);
        f.setConcurrentConsumers(2);
        f.setMaxConcurrentConsumers(4);
        return f;
    }

    @Bean("chatSummaryFactory")
    public SimpleRabbitListenerContainerFactory chatSummaryFactory(
            ConnectionFactory connectionFactory
    ) {
        SimpleRabbitListenerContainerFactory f = new SimpleRabbitListenerContainerFactory();
        f.setConnectionFactory(connectionFactory);
        f.setPrefetchCount(1);
        f.setConcurrentConsumers(1);
        f.setMaxConcurrentConsumers(1);
        return f;
    }


}

