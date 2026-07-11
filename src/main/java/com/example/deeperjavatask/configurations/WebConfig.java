package com.example.deeperjavatask.configurations;

import com.example.deeperjavatask.tracking.RequestCounterInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.Serializable;

@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer, Serializable {

    private final RequestCounterInterceptor requestCounterInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(requestCounterInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns("/api/stats");
    }
}
