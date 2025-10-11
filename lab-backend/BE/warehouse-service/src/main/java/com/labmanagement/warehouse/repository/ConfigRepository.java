package com.labmanagement.warehouse.repository;

import com.labmanagement.warehouse.model.Config;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ConfigRepository extends MongoRepository<Config, String> {

    boolean existsByName(String name);

    boolean existsByNameAndIdNot(String name, String id);
}
