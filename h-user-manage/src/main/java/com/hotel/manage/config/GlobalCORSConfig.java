package com.hotel.manage.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// 原理 : 跨域的时候,浏览器是知道跨域了,浏览器希望在请求头里加一个
//允许跨域的信息,现在把这个信息加在网关里,今后所有请求都会允许跨域;

@Configuration
public class GlobalCORSConfig implements WebMvcConfigurer {

    @Autowired
    private ApiProperties prop;

    @Bean
    public FilterRegistrationBean<CorsFilter> corsFilter() {
        //1.添加CORS配置信息
        CorsConfiguration config = new CorsConfiguration();
        ApiProperties.CorsConfig corsConfig = prop.getCors();
        //1) 允许的域,不要写*，否则cookie就无法使用了
        corsConfig.getAllowedOriginPatterns().forEach(config::addAllowedOriginPattern);
        //2) 是否发送Cookie信息
        config.setAllowCredentials(corsConfig.getAllowCredentials());
        //3) 允许的请求方式
        corsConfig.getAllowedMethods().forEach(config::addAllowedMethod);
        // 4）允许的头信息
        corsConfig.getAllowedHeaders().forEach(config::addAllowedHeader);
        // 5）配置有效期
        config.setMaxAge(corsConfig.getMaxAge());

        //2.添加映射路径，我们拦截一切请求
        UrlBasedCorsConfigurationSource configSource = new UrlBasedCorsConfigurationSource();
        configSource.registerCorsConfiguration(corsConfig.getFilterPath(), config);

        //3.返回新的CorsFilter.
        FilterRegistrationBean<CorsFilter> bean = new FilterRegistrationBean<>(new CorsFilter(configSource));
        bean.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return bean;
    }

}
