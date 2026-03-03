package com.hotel.analysis;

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
public class AnalysisApplication implements CommandLineRunner, DisposableBean {

    public static void main(String[] args) {
        try {
            SpringApplication.run(AnalysisApplication.class, args);
        } catch (Exception e) {
            log.error("RawData分析处理 h-analysis 启动报错 : ", e);
        }
    }

    @Override
    public void destroy() {
        log.info("RawData分析处理 h-analysis 关闭------>>服务关闭");
    }

    @Override
    public void run(String... args) {
        log.info("RawData分析处理 h-analysis 启动成功------>>启动完毕");
    }

}
