package com.hotel.manage.config;

import com.alibaba.fastjson.support.spring.GenericFastJsonRedisSerializer;
import com.hotel.common.constants.SecurityConstants;
import com.hotel.common.utils.ResponseUtil;
import com.hotel.manage.common.security.TokenManager;
import com.hotel.manage.user.filter.TokenAuthFilter;
import com.hotel.manage.user.filter.TokenLoginFilter;
import com.hotel.manage.user.security.MyAccessDeniedHandler;
import com.hotel.manage.user.security.TokenLogoutHandler;
import com.hotel.manage.user.security.UnAuthEntryPoint;
import com.hotel.manage.user.service.impl.UserServiceImpl;
import com.hotel.model.response.code.CommonCode;
import com.hotel.model.response.result.ResponseResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.data.redis.RedisProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.cache.RedisCache;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.cache.RedisCacheWriter;
import org.springframework.data.redis.connection.RedisPassword;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.builders.WebSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.core.userdetails.cache.SpringCacheBasedUserCache;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.firewall.HttpStatusRequestRejectedHandler;
import org.springframework.security.web.firewall.RequestRejectedException;
import org.springframework.security.web.firewall.RequestRejectedHandler;
import org.springframework.util.StringUtils;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Slf4j
@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
@EnableConfigurationProperties({RedisProperties.class})
public class SecurityConfig {

    @Lazy
    @Autowired
    UserServiceImpl userService;
    @Lazy
    @Autowired
    StringRedisTemplate redisTemplate;
    @Autowired
    ApiProperties prop;
    @Autowired
    RedisProperties redisProperties;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(SecurityConstants.STRENGTH);
    }

    @Bean
    public TokenManager tokenManager() {
        return new TokenManager(prop.getTokenKey());
    }

    private RedisCacheConfiguration redisCacheConfiguration() {
//        ParserConfig.getGlobalInstance().addAccept("org.springframework.security.core.authority.SimpleGrantedAuthority");
        RedisSerializationContext.SerializationPair<Object> pair = RedisSerializationContext.SerializationPair
                .fromSerializer(new GenericFastJsonRedisSerializer());
        return RedisCacheConfiguration.defaultCacheConfig()
                .serializeValuesWith(pair);
    }

    @Bean
    public LettuceConnectionFactory redisConnectionFactory() {
        RedisStandaloneConfiguration redisStandaloneConfiguration = new RedisStandaloneConfiguration(redisProperties.getHost(), redisProperties.getPort());
        redisStandaloneConfiguration.setUsername(redisProperties.getUsername());
        redisStandaloneConfiguration.setDatabase(redisProperties.getDatabase());
        if (StringUtils.hasLength(redisProperties.getPassword()))
            redisStandaloneConfiguration.setPassword(redisProperties.getPassword());
        return new LettuceConnectionFactory(redisStandaloneConfiguration);
    }


    @Bean
    public RedisCacheManager selfRedisCacheManager(LettuceConnectionFactory connectionFactory) {
        return new RedisCacheManager(RedisCacheWriter.nonLockingRedisCacheWriter(connectionFactory), redisCacheConfiguration());
    }

    @Bean
    public RedisCache redisCache(LettuceConnectionFactory connectionFactory) {
        return new UserRedisCacheManager(RedisCacheWriter.nonLockingRedisCacheWriter(connectionFactory), redisCacheConfiguration())
                .createRedisCache("user:cache2", redisCacheConfiguration());
    }

    @Bean
    public SpringCacheBasedUserCache springCacheBasedUserCache(LettuceConnectionFactory connectionFactory) {
        return new SpringCacheBasedUserCache(redisCache(connectionFactory));
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration)
            throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    public AuthenticationProvider daoAuthenticationProvider() {
        DaoAuthenticationProvider daoAuthenticationProvider = new DaoAuthenticationProvider();
        daoAuthenticationProvider.setUserDetailsService(userService);
        daoAuthenticationProvider.setPasswordEncoder(passwordEncoder());
        daoAuthenticationProvider.setHideUserNotFoundExceptions(false);
        return daoAuthenticationProvider;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
        AuthenticationManager authenticationManager = authenticationManager(httpSecurity
                .getSharedObject(AuthenticationConfiguration.class));
        httpSecurity.exceptionHandling()
                .accessDeniedHandler(new MyAccessDeniedHandler())
                .authenticationEntryPoint(new UnAuthEntryPoint())
                .and().csrf().disable()
                .authorizeRequests()
                .anyRequest().authenticated()

                .and()
                .logout().logoutUrl("/user/logout")
                .addLogoutHandler(new TokenLogoutHandler(tokenManager(), userService, redisTemplate))

                .and()
                .addFilter(new TokenLoginFilter(tokenManager(), userService, redisTemplate, authenticationManager))
                .addFilter(new TokenAuthFilter(tokenManager(), userService, authenticationManager, redisTemplate))
                .httpBasic();
        httpSecurity.authenticationProvider(daoAuthenticationProvider());
        return httpSecurity.build();
    }

    @Bean
    public WebSecurityCustomizer webSecurityCustomizer() {
        return web -> {
            WebSecurity.IgnoredRequestConfigurer ignoring = web.ignoring();
            prop.getIgnore().forEach(ignoring::antMatchers);
            ignoring.antMatchers("/notify");
        };
    }

    @Bean
    public RequestRejectedHandler requestRejectedHandler() {
        return new HttpStatusRequestRejectedHandler() {
            @Override
            public void handle(HttpServletRequest request, HttpServletResponse response
                    , RequestRejectedException requestRejectedException) throws IOException {
                log.warn("非法请求 : url={}  user = {}", request.getRequestURI(), request.getUserPrincipal());
                ResponseUtil.out(response, new ResponseResult<>(CommonCode.INVALID_PARAM));
            }
        };
    }

}