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
public class CatalogNumberService implements CatalogNumberInterface{

      @Autowired
  private CatalogNumberRepository catalogNumberRepository;

private CatalogNumberOutputDTO toDTO(CatalogNumber catalogNumber){
   return CatalogNumberOutputDTO.builder()
   .id(catalogNumber.getId())
   .catalogNumber(catalogNumber.getCatalogNumber())
   .build();

}

@Override
public  CatalogNumberOutputDTO getCatalogNumberById(String id){
            ErrorHandler.validateObjectId(id);
        CatalogNumber catalogNumber = catalogNumberRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Active catalog number not found with ID: " + id));
        return toDTO(catalogNumber);
}


    @Override
    public List<CatalogNumberOutputDTO> getAllCatalogNumber(){
        return catalogNumberRepository.findAll().stream()
             .map(this::toDTO)
            .collect(Collectors.toList());
    }


}
