package com.labmanagement.patient.repository;

import com.labmanagement.patient.model.Patient;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PatientRepository extends MongoRepository<Patient, String> {

    // 🔍 Kiểm tra email trùng khi tạo mới
    Optional<Patient> findByEmail(String email);

    // 🔍 Kiểm tra email trùng khi cập nhật (ngoại trừ chính bản ghi hiện tại)
    Optional<Patient> findByEmailAndIdNot(String email, String id);
}
