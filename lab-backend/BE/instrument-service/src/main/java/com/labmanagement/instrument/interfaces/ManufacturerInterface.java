package com.labmanagement.instrument.interfaces;

import com.labmanagement.instrument.dto.ManufacturerOutputDTO;

import java.util.List;
public interface ManufacturerInterface {
    
    List<ManufacturerOutputDTO> getAllManufacturer();

    ManufacturerOutputDTO getManufacturerById(String id);

}
