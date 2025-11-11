package com.labmanagement.warehouse.interfaces;

import com.labmanagement.warehouse.dto.*;

import java.util.List;
public interface PurchaseOrderInterface {
    
    List<PurchaseOrderOuputDTO> getAllPO();

    PurchaseOrderOuputDTO getPOById(String id);

}
