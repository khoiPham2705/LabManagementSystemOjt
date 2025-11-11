package com.labmanagement.warehouse.repository;

import com.labmanagement.warehouse.model.Unit;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UnitRepository extends MongoRepository<Unit, String>{

List<Unit> findAll();
    
}
