package com.orangecode.tianmu.config;
import com.orangecode.tianmu.interceptor.JWTInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private JWTInterceptor jwtInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/loadtest/**",  // 压测接口
                        "/actuator/**",  // 监控接口
                        "/video/send/bullet",  // 弹幕发送接口（压测用）
                        "/video/bullets/**",  // 弹幕查询接口（压测用）
                        "/error"
                );
    }
}
