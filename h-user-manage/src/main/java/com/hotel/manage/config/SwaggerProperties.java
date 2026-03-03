package com.hotel.manage.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "swagger")
public class SwaggerProperties {

    private String pathMapping;//swagger映射路径,接口文档中的访问前缀,走网关时使用
    private Boolean enable;//是否开启swagger，生产环境一般关闭，所以这里定义一个变量
    private String applicationName;//项目应用名
    private String applicationVersion;//项目版本信息
    private String applicationDescription;//项目描述信息
    private String tryHost;//接口调试地址
}
