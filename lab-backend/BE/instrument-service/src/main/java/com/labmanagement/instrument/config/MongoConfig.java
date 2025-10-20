package com.labmanagement.instrument.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.data.mongodb.core.SimpleMongoClientDatabaseFactory;

@Configuration
public class MongoConfig {

    //Inject values from application.properties
    @Value("${spring.data.mongodb.uri}")
    private String mongoUri;

    @Value("${spring.data.mongodb.database}")
    private String dbName;

    /**
     * Equivalent to:
     * await mongoose.connect(uri, { dbName });
     */
    @Bean
    public MongoDatabaseFactory mongoDatabaseFactory() {
        System.out.println("Connecting to MongoDB database: " + dbName);
        return new SimpleMongoClientDatabaseFactory(mongoUri);
    }

    /**
     * Provides a MongoTemplate bean for manual queries if needed
     */
    @Bean
    public MongoTemplate mongoTemplate(MongoDatabaseFactory mongoDatabaseFactory) {
        return new MongoTemplate(mongoDatabaseFactory);
    }
}
