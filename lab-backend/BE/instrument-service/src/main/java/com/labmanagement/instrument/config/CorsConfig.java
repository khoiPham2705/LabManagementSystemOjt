package com.labmanagement.instrument.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.lang.NonNull;

@Configuration
public class CorsConfig {


    @Value("${client.url}")
    private String clientUrl;


    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(@NonNull CorsRegistry registry) {
                

                registry.addMapping("/reagents/**")
                        .allowedOrigins(clientUrl) 
                        .allowedMethods("GET", "POST", "PATCH", "DELETE", "OPTIONS")
                        .allowedHeaders("*")
                        .allowCredentials(true);

                 registry.addMapping("/vendors/**")
                        .allowedOrigins(clientUrl) 
                        .allowedMethods("GET", "POST", "PATCH", "DELETE", "OPTIONS")
                        .allowedHeaders("*")
                        .allowCredentials(true);       
                    
                 registry.addMapping("/catalogNumbers/**")
                        .allowedOrigins(clientUrl) 
                        .allowedMethods("GET", "POST", "PATCH", "DELETE", "OPTIONS")
                        .allowedHeaders("*")
                        .allowCredentials(true);       
                        
                 registry.addMapping("/lotNumbers/**")
                        .allowedOrigins(clientUrl) 
                        .allowedMethods("GET", "POST", "PATCH", "DELETE", "OPTIONS")
                        .allowedHeaders("*")
                        .allowCredentials(true);      
                        
                 registry.addMapping("/manufacturers/**")
                        .allowedOrigins(clientUrl) 
                        .allowedMethods("GET", "POST", "PATCH", "DELETE", "OPTIONS")
                        .allowedHeaders("*")
                        .allowCredentials(true);    
            }
        };
    }
}
