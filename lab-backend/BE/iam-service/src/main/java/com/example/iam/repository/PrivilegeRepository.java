package com.example.iam.repository;

import com.example.iam.model.Privilege;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PrivilegeRepository extends MongoRepository<Privilege, String> {
    List<Privilege> findByIdIn(List<String> ids);
}