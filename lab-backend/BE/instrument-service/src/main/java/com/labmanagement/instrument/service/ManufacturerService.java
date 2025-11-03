package com.labmanagement.instrument.service;

import com.labmanagement.instrument.dto.*;
import com.labmanagement.instrument.interfaces.*;
import com.labmanagement.instrument.model.*;
import com.labmanagement.instrument.repository.*;
import com.labmanagement.instrument.util.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ManufacturerService implements ManufacturerInterface{
    
  @Autowired
  private ManufacturerRepository manufacturerRepository;

private ManufacturerOutputDTO toDTO(Manufacturer manufacturer){
   return ManufacturerOutputDTO.builder()
   .id(manufacturer.getId())
   .manufacturer(manufacturer.getManufacturer())
   .build();

}

@Override
public  ManufacturerOutputDTO getManufacturerById(String id){
            ErrorHandler.validateObjectId(id);
        Manufacturer manufacturer = manufacturerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Active manufacturer not found with ID: " + id));
        return toDTO(manufacturer);
}


    @Override
    public List<ManufacturerOutputDTO> getAllManufacturer(){
        return manufacturerRepository.findAll().stream()
             .map(this::toDTO)
            .collect(Collectors.toList());
    }


}
