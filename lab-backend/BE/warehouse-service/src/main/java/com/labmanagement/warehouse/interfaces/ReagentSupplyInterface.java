package com.labmanagement.warehouse.interfaces;

import com.labmanagement.warehouse.dto.ReagentSupplyFilterDTO;
import com.labmanagement.warehouse.dto.ReagentSupplyInputDTO;
import com.labmanagement.warehouse.dto.ReagentSupplyOutputDTO;
import java.util.List;


public interface ReagentSupplyInterface {
    

    ReagentSupplyOutputDTO logNewSupplyReceipt(ReagentSupplyInputDTO inputDTO);

    List<ReagentSupplyOutputDTO> getSupplyHistory(ReagentSupplyFilterDTO filterDTO);

    ReagentSupplyOutputDTO getSupplyById(String id);

}
