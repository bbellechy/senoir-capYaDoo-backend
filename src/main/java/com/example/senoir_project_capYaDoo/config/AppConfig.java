package com.example.senoir_project_capYaDoo.config;

import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@AllArgsConstructor
public class AppConfig implements WebMvcConfigurer {
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("*") // dev เท่านั้น! ใน production ใส่ domain ของ frontend
                .allowedMethods("GET","POST","PUT","DELETE","OPTIONS");
    }
}
