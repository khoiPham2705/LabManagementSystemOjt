package com.labmanagement.warehouse.repository;

import com.labmanagement.warehouse.model.Config;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface ConfigRepository extends MongoRepository<Config, String> {

  List<Config> findAllByIsDeletedFalseOrderByCreatedAtDesc();

    Optional<Config> findByNameAndIsDeletedFalse(String name);

    Optional<Config> findByNameAndIdNotAndIsDeletedFalse(String name, String id);

    Optional<Config> findByIdAndIsDeletedFalse(String id);
    
     List<Config> findByIsDeletedFalseOrderByCreatedAtDesc();

        @Query("{ 'isDeleted': false, '$or': [ " +
           "{ 'name': { $regex: ?0, $options: 'i' } }, " +
           "{ 'catalogNumber': { $regex: ?0, $options: 'i' } }, " +
           "{ 'lotNumber': { $regex: ?0, $options: 'i' } }, " +
           "{ 'manufacturer': { $regex: ?0, $options: 'i' } } ] }")

    Page<Config> searchActiveConfig(String searchTerm, Pageable pageable);

    Page<Config> findByIsDeletedFalse(Pageable pageable);

    Config findByConfigCodeAndIsDeletedFalse(String configCode);


    List<Config> findAllByIdInAndIsDeletedFalse(Collection<String> ids);


    boolean existsByName(String name);

    boolean existsByNameAndIdNot(String name, String id);

    List<Config> findAllByOrderByCreatedAtDesc();

    Config findByConfigCode(String configCode);
}
