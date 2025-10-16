package com.labmanagement.instrument;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

@SpringBootApplication
@EnableMongoAuditing  //Enables @CreatedDate and @LastModifiedDate
@EnableDiscoveryClient//Registers this service with the Eureka Server
public class InstrumentApplication {

    public static void main(String[] args) {
        SpringApplication.run(InstrumentApplication.class, args);
        System.out.println(" Instrument Service is running...");
    }
}
