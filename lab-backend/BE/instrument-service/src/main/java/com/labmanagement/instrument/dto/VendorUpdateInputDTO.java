package com.labmanagement.instrument.dto;

import lombok.Data;

/**
 * DTO for updating an existing Vendor record.
 */
@Data
public class VendorUpdateInputDTO {
     
    private String vendorName;

    private String contact;
}
