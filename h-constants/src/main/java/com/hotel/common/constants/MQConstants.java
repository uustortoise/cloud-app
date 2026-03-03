package com.hotel.common.constants;

/**
 * RabbitMQ 常量定义
 */
public interface MQConstants {

    // 定义交换机
    interface Exchange {
        String EX_NXT_BOARDING_MESSAGE = "ex.nxt.boarding.message";
        String EX_NXT_BOARDING_MESSAGE_DEAD = "ex.nxt.boarding.message.dead";
        String EX_REPORT_MESSAGE = "ex.report.message";
        String EX_REPORT_MESSAGE_DEAD = "ex.report.message.dead";
        String EX_NOTIFICATION_MESSAGE = "ex.notification.message";
        String EX_NOTIFICATION_MESSAGE_DEAD = "ex.notification.message.dead";
        String EX_CHAT_MESSAGE = "ex.chat.message";
        String EX_CHAT_MESSAGE_DEAD = "ex.chat.message.dead";
        String EX_CHAT_SUMMARY = "ex.chat.summary";
        String EX_CHAT_SUMMARY_DEAD = "ex.chat.summary.dead";
    }

    // 定义路由key
    interface RoutingKey {
        String RK_NXT_BOARDING_MESSAGE = "rk.nxt.boarding.message";
        String RK_NXT_BOARDING_MESSAGE_DEAD = "rk.nxt.boarding.message.dead";
        String RK_REPORT_MESSAGE = "rk.report.message";
        String RK_REPORT_MESSAGE_DEAD = "rk.report.message.dead";
        String RK_NOTIFICATION_MESSAGE = "rk.notification.message";
        String RK_NOTIFICATION_MESSAGE_DEAD = "rk.notification.message.dead";
        String RK_CHAT_GENERATE = "rk.chat.generate";
        String RK_CHAT_GENERATE_DEAD = "rk.chat.generate.dead";
        String RK_CHAT_SUMMARY = "rk.chat.summary";
        String RK_CHAT_SUMMARY_DEAD = "rk.chat.summary.dead";
    }

    // 定义队列
    interface Queue {
        String Q_NXT_BOARDING_MESSAGE = "q.nxt.boarding.message";
        String Q_NXT_BOARDING_MESSAGE_DEAD = "q.nxt.boarding.message.dead";
        String Q_REPORT_MESSAGE = "q.report.message";
        String Q_REPORT_MESSAGE_DEAD = "q.report.message.dead";
        String Q_NOTIFICATION_MESSAGE = "q.notification.message";
        String Q_NOTIFICATION_MESSAGE_DEAD = "q.notification.message.dead";
        String Q_CHAT_GENERATE = "q.chat.generate";
        String Q_CHAT_GENERATE_DEAD = "q.chat.generate.dead";
        String Q_CHAT_SUMMARY = "q.chat.summary";
        String Q_CHAT_SUMMARY_DEAD = "q.chat.summary.dead";
    }
}
