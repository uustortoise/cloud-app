package com.hotel.manage.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

@Data
@Component
@ConfigurationProperties(prefix = "api")
public class ApiProperties {

    private List<String> ignore;
    private CorsConfig cors;
    private String tokenKey;
    private String hotelUrl;
    private String hotelToken;
    private String alionzUrl;
    private String alionzUser;
    private String alionzPwd;

    @Data
    public static class CorsConfig {
        private List<String> allowedOriginPatterns;
        private Boolean allowCredentials;
        private List<String> allowedMethods;
        private List<String> allowedHeaders;
        private Long maxAge;
        private String filterPath;
    }
}
