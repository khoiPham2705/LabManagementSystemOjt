package com.labmanagement.instrument.dto;

import lombok.Builder;
import lombok.Data;

/**
 * DTO for creating a new Vendor record.
 */
@Data
@Builder
public class VendorInputDTO {

    private String vendorName;

    private String contact;
}
