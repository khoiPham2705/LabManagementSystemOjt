package com.labmanagement.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * Main application class for the API Gateway Service.
 * @SpringBootApplication initializes the Spring context.
 * @EnableDiscoveryClient registers this gateway with the Eureka server
 * and allows it to resolve service names (like 'instrument-service').
 */
@SpringBootApplication
@EnableDiscoveryClient
public class GatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
        System.out.println(" API Gateway Service is running on port 8762...");
    }
}