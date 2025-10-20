package com.example.iam;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class IamApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(IamApplication.class, args);
        System.out.println("IAM Service is running on port 5000");
    }
}