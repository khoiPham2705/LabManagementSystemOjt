package com.labmanagement.testorder.repository;

import com.labmanagement.testorder.model.TestOrderAccessLog;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TestOrderAccessLogRepository  extends MongoRepository<TestOrderAccessLog, String> {
}

