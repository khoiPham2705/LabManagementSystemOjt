package com.labmanagement.instrument;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

@SpringBootApplication
@EnableMongoAuditing  //Enables @CreatedDate and @LastModifiedDate in your model
public class InstrumentApplication {

    public static void main(String[] args) {
        SpringApplication.run(InstrumentApplication.class, args);
        System.out.println(" Instrument Service is running...");
    }
}
