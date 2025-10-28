package com.labmanagement.instrument.dto;

import lombok.Builder;
import lombok.Data;


/**
 * DTO for sending Vendor data in API responses.
 */
@Data
@Builder
public class VendorOutputDTO {
    
    private String id;
    private String vendorCode;
    private String vendorName;
    private String contact;

}
