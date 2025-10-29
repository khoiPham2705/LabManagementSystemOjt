package com.labmanagement.warehouse.interfaces;


import com.labmanagement.warehouse.dto.ReagentSupplyInputDTO;
import com.labmanagement.warehouse.dto.ReagentSupplyOutputDTO;
import org.springframework.data.domain.Page;


public interface ReagentSupplyInterface {
    

    ReagentSupplyOutputDTO logNewSupplyReceipt(ReagentSupplyInputDTO inputDTO);

     Page<ReagentSupplyOutputDTO> getSupplyHistory( 
        String searchTerm,
        int page, 
        int size, 
        String sortBy, 
        String sortDirection
    );

    ReagentSupplyOutputDTO getSupplyById(String id);

}
