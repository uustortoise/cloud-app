package com.hotel.gateway;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@Slf4j
@SpringBootApplication(scanBasePackages = "com.hotel")
@EnableDiscoveryClient
public class GateWayApplication implements CommandLineRunner, DisposableBean {
    public static void main(String[] args) {
        try {
            SpringApplication.run(GateWayApplication.class, args);
        } catch (Exception e) {
            log.error("服务网关 h-gateway 启动报错 : ", e);
        }
    }

    @Override
    public void destroy() {
        log.info("服务网关 h-gateway 关闭------>>服务关闭");
    }

    @Override
    public void run(String... args) {
        log.info("服务网关 h-gateway 启动成功------>>启动完毕");
    }

}
