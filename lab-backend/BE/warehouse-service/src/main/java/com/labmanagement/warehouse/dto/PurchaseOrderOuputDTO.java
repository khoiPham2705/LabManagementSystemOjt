package com.labmanagement.warehouse.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PurchaseOrderOuputDTO {
    private String id;
    private String purchaseOrder;
}
