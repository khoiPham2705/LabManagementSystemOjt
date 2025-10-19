package com.labmanagement.testorder.service;

import com.labmanagement.testorder.model.TestOrder;
import com.labmanagement.testorder.repository.TestOrderRepository;
import com.labmanagement.testorder.dto.TestOrderInputDTO;
import com.labmanagement.testorder.dto.TestOrderOutputDTO;
import com.labmanagement.testorder.dto.PatientSummaryDTO; 
import com.labmanagement.testorder.service.PatientServiceClient; 
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.Map;
import java.util.Date;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.ArrayList;
import java.util.Optional;

@Service
public class TestOrderService {

    private final TestOrderRepository testOrderRepository;
    private final PatientServiceClient patientServiceClient;

    private static final List<String> VALID_STATUSES = List.of("Pending", "Completed", "Cancelled");

    public TestOrderService(TestOrderRepository testOrderRepository, PatientServiceClient patientServiceClient) {
        this.testOrderRepository = testOrderRepository;
        this.patientServiceClient = patientServiceClient;
    }


    private void validateTestOrderInput(TestOrderInputDTO dto, Map<String, String> errors) {
        if (!patientServiceClient.getPatientByCode(dto.getPatientCode()).isPresent()) {
            errors.put("patientCode", "The patient code does not exist or is deleted.");
        }
        if (dto.getComment() != null) {
            if (dto.getComment().stream().anyMatch(String::isBlank)) {
                errors.put("comment", "Comments cannot contain empty or blank messages.");
            }
        }
        if (dto.getStatus() != null && !VALID_STATUSES.contains(dto.getStatus())) {
            errors.put("status", "Status must be one of: " + VALID_STATUSES);
        }
    }

    public String generateNextOrderCode() {
        Optional<TestOrder> latest = testOrderRepository.findTopByOrderByOrderCodeDesc();
        String prefix = "TO-";
        int nextNumber = 1;
        if (latest.isPresent() && latest.get().getOrderCode() != null) {
            try {
                String latestCode = latest.get().getOrderCode();
                String numberPart = latestCode.replace(prefix, "");
         
                nextNumber = Integer.parseInt(numberPart) + 1;
            } catch (NumberFormatException ignored) { }
        }
        return String.format("%s%04d", prefix, nextNumber); 
    }
    
    // =========================================================================

    
    public TestOrderOutputDTO mapToOutputDTO(TestOrder order, PatientSummaryDTO livePatientData) {
        
   
        
        return TestOrderOutputDTO.builder()
            .id(order.getId())
            .orderCode(order.getOrderCode())
            .patientCode(order.getPatientCode())
            .patientName(order.getPatientName())
            .gender(order.getGender())
            .age(order.getAge())
            .dateOfBirth(order.getDateOfBirth()) 
            .status(order.getStatus())
            .testTypes(order.getTestTypes())
            .comment(order.getComment())
            
     
            .patientPhone(livePatientData.getPhone()) 
            .patientEmail(livePatientData.getEmail())
            
  
            .createdBy(order.getCreatedBy())
            .createdAt(order.getCreatedAt())
            .updatedAt(order.getUpdatedAt())
            .build();
    }
    
    public TestOrderOutputDTO createTestOrder(TestOrderInputDTO dto, String userId) {
        
        Map<String, String> errors = new HashMap<>();
        validateTestOrderInput(dto, errors);

        if (!errors.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, errors.toString());
        }

 
        Optional<PatientSummaryDTO> patientOpt = patientServiceClient.getPatientByCode(dto.getPatientCode());
        PatientSummaryDTO patient = patientOpt.get(); 
        
 
        LocalDate dob = patient.getDateOfBirth().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        long age = ChronoUnit.YEARS.between(dob, LocalDate.now());


 
        TestOrder order = new TestOrder();

        order.setOrderCode(generateNextOrderCode()); 
        order.setPatientCode(dto.getPatientCode());
        order.setPatientName(patient.getFullName()); 
        order.setDateOfBirth(patient.getDateOfBirth());
        order.setAge((int) age); 
        order.setGender(patient.getGender());
        order.setTestTypes(dto.getTestTypes());
        order.setComment(dto.getComment() != null ? dto.getComment() : new ArrayList<>());
        order.setStatus(dto.getStatus() != null ? dto.getStatus() : "Pending");
        order.setRunAt(dto.getRunAt());
        order.setRunBy(dto.getRunBy());
        order.setCreatedBy(userId);
        order.setCreatedAt(new Date()); 
        order.setIsDeleted(false);


        TestOrder savedOrder = testOrderRepository.save(order);
        

        return mapToOutputDTO(savedOrder, patient);
    }
}