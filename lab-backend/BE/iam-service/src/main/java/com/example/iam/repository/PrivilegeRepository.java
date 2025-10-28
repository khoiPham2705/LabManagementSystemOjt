package com.example.iam.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.example.iam.model.Privilege;

@Repository
public interface PrivilegeRepository extends MongoRepository<Privilege, String> {
    List<Privilege> findByIdIn(List<String> ids);
    
    List<Privilege> findByIsDefault(Boolean isDefault);
}