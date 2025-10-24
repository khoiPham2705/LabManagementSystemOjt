package com.labmanagement.testorder.repository;

import com.labmanagement.testorder.model.RawResultQueue;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RawResultQueueRepository extends MongoRepository<RawResultQueue, String>   {
    List<RawResultQueue> findByStatusIn(List<String> statuses);
}
