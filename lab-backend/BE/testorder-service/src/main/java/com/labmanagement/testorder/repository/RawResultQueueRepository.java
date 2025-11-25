package com.labmanagement.testorder.repository;

import com.labmanagement.testorder.model.RawResultQueue;

import java.util.List;
import java.util.Date;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;


@Repository
public interface RawResultQueueRepository extends MongoRepository<RawResultQueue, String>   {
    List<RawResultQueue> findByStatusIn(List<String> statuses);


    @Transactional
    void deleteByReceivedAtBeforeAndStatus(Date expiryDate, String status);
}
