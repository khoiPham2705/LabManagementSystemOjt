package com.labmanagement.warehouse;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.web.reactive.function.client.WebClient;
// import org.springframework.cloud.openfeign.*;

@SpringBootApplication
@EnableMongoAuditing  //Enables @CreatedDate and @LastModifiedDate in your model
@EnableDiscoveryClient
// @EnableFeignClients(basePackages = "com.labmanagement.warehouse.client")
public class WarehouseApplication {

    public static void main(String[] args) {
        SpringApplication.run(WarehouseApplication.class, args);
        System.out.println(" Warehouse Service is running...");
    }

    @Bean
    @LoadBalanced
    public WebClient.Builder loadBalancedWebClientBuilder() {
        return WebClient.builder();
    }
}
