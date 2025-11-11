package com.labmanagement.warehouse.interfaces;

import com.labmanagement.warehouse.dto.UnitOutputDTO;

import java.util.List;
public interface UnitInterface {
    
List<UnitOutputDTO> getAllUnit();

UnitOutputDTO getUnitById(String id);

}
