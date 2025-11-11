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
public class UnitService implements UnitInterface {
    @Autowired
    private UnitRepository unitRepository;

    private UnitOutputDTO toDto(Unit unit){
        return UnitOutputDTO.builder()
        .id(unit.getId())
        .unit(unit.getUnit())
        .build();
    }

    @Override
    public UnitOutputDTO getUnitById(String id){
        ErrorHandler.validateObjectId(id);
        Unit unit = unitRepository.findById(id)
        .orElseThrow(() -> new RuntimeException("Active unit not found with ID: " + id));
        return toDto(unit);
    }

    @Override
    public List<UnitOutputDTO> getAllUnit(){
        return unitRepository.findAll().stream()
        .map(this::toDto)
        .collect(Collectors.toList());
    }
}
