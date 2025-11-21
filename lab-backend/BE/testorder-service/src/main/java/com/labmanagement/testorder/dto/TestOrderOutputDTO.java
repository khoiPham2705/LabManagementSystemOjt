package com.labmanagement.testorder.dto;

import lombok.Data;
import lombok.Builder;
import java.util.Date;
import java.util.List;

import com.labmanagement.testorder.model.TestOrder;

@Data
@Builder
public class TestOrderOutputDTO {
    

    private String id;
    private String orderCode; 
    private String patientCode;
    private String medicalRecordCode;
    
   
    private String patientName; 
    private String gender;
    private Date dateOfBirth;
    private int age;
    
   
    private String patientPhone;
    private String patientEmail;
    

    private String status;
    private List<String> testTypes;

    private List<TestProcessDetailDTO> testDetails;


    private List<TestOrder.CommentEntry> comments;
    private List<String> testResultIds;
    
   
    private String createdBy;
    private Date createdAt;
    private Date updatedAt;
}