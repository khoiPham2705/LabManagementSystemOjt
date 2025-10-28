package com.labmanagement.instrument.interfaces;

import com.labmanagement.instrument.dto.VendorInputDTO;
import com.labmanagement.instrument.dto.VendorOutputDTO;
import com.labmanagement.instrument.dto.VendorUpdateInputDTO;

import java.util.List;

/**
 * Defines the contract for Vendor management operations.
 */
public interface VendorInterface {

    VendorOutputDTO createVendor(VendorInputDTO vendorInputDTO);

    List<VendorOutputDTO> getAllVendors();

    VendorOutputDTO getVendorById(String id);

    VendorOutputDTO getVendorByVendorCode(String vendorCode);

    VendorOutputDTO updateVendor(String id, VendorUpdateInputDTO vendorUpdateInputDTO);

    boolean deleteVendor(String id);
}
