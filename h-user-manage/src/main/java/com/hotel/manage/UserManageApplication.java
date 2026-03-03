package com.hotel.manage;

import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@Slf4j
@SpringBootApplication(scanBasePackages = "com.hotel")
@MapperScan(value = {"com.hotel.manage.*.dao", "com.hotel.manage.chat.mapper"})
public class UserManageApplication implements CommandLineRunner, DisposableBean {

    public static void main(String[] args) {
        try {
            SpringApplication.run(UserManageApplication.class, args);
        } catch (Exception e) {
            log.error("后台管理 user-manage 启动报错 : ", e);
        }
    }

    @Override
    public void destroy() {
        log.info("后台管理 user-manage 关闭------>>服务关闭");
    }

    @Override
    public void run(String... args) {
        log.info("后台管理 user-manage 启动成功------>>启动完毕");
    }

}
