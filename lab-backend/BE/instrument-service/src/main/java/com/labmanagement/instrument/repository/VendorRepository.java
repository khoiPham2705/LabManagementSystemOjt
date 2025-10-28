package com.labmanagement.instrument.repository;

import com.labmanagement.instrument.model.Vendor;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VendorRepository extends MongoRepository<Vendor, String> {

    /**
     * Finds a vendor by its unique business ID and checks if it's not soft-deleted.
     */
    Optional<Vendor> findByVendorCodeAndIsDeletedFalse(String VendorCode);

    /**
     * Finds a vendor by its unique business ID, regardless of soft-delete status.
     */
    Optional<Vendor> findByVendorCode(String VendorCode);

    Optional<Vendor> findByIdAndIsDeletedFalse(String id);

    Optional<Vendor> findByVendorNameAndIsDeletedFalse(String vendorName);

    Optional<Vendor> findByVendorNameAndIdNotAndIsDeletedFalse(String vendorName, String id);

    Optional<Vendor> findByContactAndIsDeletedFalse(String contact);

    Optional<Vendor> findByContactAndIdNotAndIsDeletedFalse(String contact, String id);
    /**
     * Finds all active (non-deleted) vendors.
     */
    List<Vendor> findByIsDeletedFalse();

        long countByIsDeletedFalse();
    
    /**
     * Finds an active vendor by ID, excluding the current ID (for update duplicate check)
     */
     Optional<Vendor> findByVendorCodeAndIdNotAndIsDeletedFalse(String VendorCode, String id);
}
