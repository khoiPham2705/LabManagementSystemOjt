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
public class LotNumberService implements LotNumberInterface{
    
  @Autowired
  private LotNumberRepository lotNumberRepository;

private LotNumberOutputDTO toDTO(LotNumber lotNumber){
   return LotNumberOutputDTO.builder()
   .id(lotNumber.getId())
   .lotNumber(lotNumber.getLotNumber())
   .build();

}

@Override
public  LotNumberOutputDTO getLotNumberById(String id){
            ErrorHandler.validateObjectId(id);
        LotNumber lotNumber = lotNumberRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Active lot number not found with ID: " + id));
        return toDTO(lotNumber);
}


    @Override
    public List<LotNumberOutputDTO> getAllLotNumber(){
        return lotNumberRepository.findAll().stream()
             .map(this::toDTO)
            .collect(Collectors.toList());
    }

}
