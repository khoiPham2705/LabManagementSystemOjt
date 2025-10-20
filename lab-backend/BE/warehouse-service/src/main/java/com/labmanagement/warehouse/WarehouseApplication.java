package com.labmanagement.warehouse;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.web.reactive.function.client.WebClient;

@SpringBootApplication
@EnableMongoAuditing  //Enables @CreatedDate and @LastModifiedDate in your model
@EnableDiscoveryClient
public class WarehouseApplication {

    public static void main(String[] args) {
        SpringApplication.run(WarehouseApplication.class, args);
        System.out.println(" Warehouse Service is running...");
    }

        /**
     * Configures and registers a WebClient.Builder bean.
     * The @LoadBalanced annotation modifies the builder to inject a LoadBalancer
     * that intercepts calls and resolves service names (e.g., "instrument-service")
     * to actual IP:PORT addresses via Eureka.
     * @return A load-balanced WebClient.Builder instance.
     */
    @Bean
    @LoadBalanced
    public WebClient.Builder loadBalancedWebClientBuilder() {
        return WebClient.builder();
    }
}
