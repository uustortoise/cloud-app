package com.hotel.eureka;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

@Slf4j
@EnableEurekaServer
@SpringBootApplication
public class EurekaServerApplication implements CommandLineRunner, DisposableBean {
    public static void main(String[] args) {
        try {
            SpringApplication.run(EurekaServerApplication.class, args);
        } catch (Exception e) {
            log.error("服务注册中心 h-eureka-server 启动报错 : ", e);
        }
    }

    @Override
    public void destroy() {
        log.info("服务注册中心 h-eureka-server 关闭------>>服务关闭");
    }

    @Override
    public void run(String... args) {
        log.info("服务注册中心 h-eureka-server 启动成功------>>启动完毕");
    }
}
