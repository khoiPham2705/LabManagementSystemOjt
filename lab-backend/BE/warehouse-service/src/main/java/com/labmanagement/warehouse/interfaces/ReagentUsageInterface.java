package com.labmanagement.warehouse.interfaces;

import org.springframework.data.domain.Page;

import com.labmanagement.warehouse.dto.*;

public interface ReagentUsageInterface {
 
   ReagentUsageOutputDTO logNewUsageHistory(ReagentUsageInputDTO inputDTO);

     Page<ReagentUsageOutputDTO> getUsageHistory( 
        String searchTerm,
        int page, 
        int size, 
        String sortBy, 
        String sortDirection
    );

      ReagentUsageOutputDTO getUsageById(String id);

       boolean deleteUsage(String id);

}
