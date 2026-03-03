package com.hotel.onboarding;

import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@Slf4j
@SpringBootApplication(scanBasePackages = "com.hotel")
@EnableDiscoveryClient
@MapperScan("com.hotel.*.dao")
public class OnboardingApplication implements CommandLineRunner, DisposableBean {

    public static void main(String[] args) {
        try {
            SpringApplication.run(OnboardingApplication.class, args);
        } catch (Exception e) {
            log.error("NXT消息处理 h-nxt-onboarding 启动报错 : ", e);
        }
    }

    @Override
    public void destroy() {
        log.info("NXT消息处理 h-nxt-onboarding 关闭------>>服务关闭");
    }

    @Override
    public void run(String... args) {
        log.info("NXT消息处理 h-nxt-onboarding 启动成功------>>启动完毕");
    }

}
