package com.labmanagement.warehouse.service;

import com.labmanagement.warehouse.dto.*;
import com.labmanagement.warehouse.interfaces.*;
import com.labmanagement.warehouse.model.*;
import com.labmanagement.warehouse.repository.*;
import com.labmanagement.warehouse.util.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PurchaseOrderService implements PurchaseOrderInterface{
    
@Autowired
private PurchaseOrderRepository purchaseOrderRepository;

private PurchaseOrderOuputDTO toDto(PurchaseOrder purchaseOrder){
    return PurchaseOrderOuputDTO.builder()
    .id(purchaseOrder.getId())
    .purchaseOrder(purchaseOrder.getPurchaseOrder())
    .build();
}
@Override
public PurchaseOrderOuputDTO getPOById(String id){
    ErrorHandler.validateObjectId(id);
    PurchaseOrder purchaseOrder = purchaseOrderRepository.findById(id)
    .orElseThrow(() -> new RuntimeException("Active PO is not found with ID: " + id));
    return toDto(purchaseOrder);
}

@Override
public List<PurchaseOrderOuputDTO> getAllPO(){
    return purchaseOrderRepository.findAll().stream()
    .map(this::toDto)
    .collect(Collectors.toList());
}

}
