package com.hotel.onboarding.config;

import lombok.Data;
import lombok.Getter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.HashSet;
import java.util.Set;

@Data
@Configuration
@ConfigurationProperties(prefix = "nxt")
public class NXTProperties {

    @Getter
    public static Set<Integer> saveType = new HashSet<>();

    /**
     * 需要保存的消息类型，空的时候保存所有
     */
    public void setSaveType(Set<Integer> saveType) {
        NXTProperties.saveType = saveType;
    }

}
