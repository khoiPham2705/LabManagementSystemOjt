package com.labmanagement.instrument;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
// import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.web.reactive.function.client.WebClient;

@SpringBootApplication
@EnableMongoAuditing  
@EnableDiscoveryClient
// @EnableFeignClients(basePackages = "com.labmanagement.instrument.client")
public class InstrumentApplication {

    public static void main(String[] args) {
        SpringApplication.run(InstrumentApplication.class, args);
        System.out.println(" Instrument Service is running...");
    }
        @Bean
    @LoadBalanced
    public WebClient.Builder loadBalancedWebClientBuilder() {
        return WebClient.builder();
    }
}
