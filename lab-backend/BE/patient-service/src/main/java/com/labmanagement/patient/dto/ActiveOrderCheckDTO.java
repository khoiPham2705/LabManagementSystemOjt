package com.labmanagement.patient.dto; 

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ActiveOrderCheckDTO {
    private boolean hasActiveOrders;
}