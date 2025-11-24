package com.labmanagement.patient.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;


import java.util.*;

@Document(collection = "medicalrecords")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class MedicalRecord {

    @Id
    @Hidden
    private String id;

    @Hidden
    private String medicalRecordCode;

    @Indexed
    private String patientCode;

    


    private Date visitDate = new Date();

    private List<String> testResultIds = new ArrayList<>();

    private List<String> testOrderIds = new ArrayList<>();

    private String diagnosis;
    private String clinicalNotes;

    
    // Audit 
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String createdBy = "anonymous";

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Date createdAt = new Date();

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String updatedBy;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Date updatedAt = new Date();

    @Hidden
    private List<UpdateHistory> updateHistory = new ArrayList<>();

   

    // Soft delete tracking
    @JsonProperty(value = "isDeleted", access = JsonProperty.Access.READ_ONLY)
    private boolean isDeleted = false;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Date deletedAt;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String deletedBy;


    // Nested Classes 

    @Hidden
    public static class UpdateHistory {
        private String updatedBy;
        private Date updatedAt = new Date();
        private List<String> changedFields = new ArrayList<>();

        public String getUpdatedBy() { return updatedBy; }
        public void setUpdatedBy(String updatedBy) { this.updatedBy = updatedBy; }

        public Date getUpdatedAt() { return updatedAt; }
        public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }

        public List<String> getChangedFields() { return changedFields; }
        public void setChangedFields(List<String> changedFields) { this.changedFields = changedFields; }
    }

    

   
    
    public void setId(String id) {
        this.id = id;
    }

    public String getId() { return id; }

    public String getPatientCode() { return patientCode; }
    public void setPatientCode(String patientCode) { this.patientCode = patientCode; }

    public String getMedicalRecordCode() { return medicalRecordCode; }
    public void setMedicalRecordCode(String medicalRecordCode) { this.medicalRecordCode = medicalRecordCode; }

    public Date getVisitDate() { return visitDate; }
    public void setVisitDate(Date visitDate) { this.visitDate = visitDate; }

    public List<String> getTestResultIds() { return testResultIds; }
    public void setTestResultIds(List<String> testResultIds) { this.testResultIds = testResultIds; }

    public String getDiagnosis() { return diagnosis; }
    public void setDiagnosis(String diagnosis) { this.diagnosis = diagnosis; }

    public String getClinicalNotes() { return clinicalNotes; }
    public void setClinicalNotes(String clinicalNotes) { this.clinicalNotes = clinicalNotes; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public String getUpdatedBy() { return updatedBy; }
    public void setUpdatedBy(String updatedBy) { this.updatedBy = updatedBy; }

    public Date getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }

    public List<UpdateHistory> getUpdateHistory() { return updateHistory; }
    public void setUpdateHistory(List<UpdateHistory> updateHistory) { this.updateHistory = updateHistory; }

    public boolean getIsDeleted() { return isDeleted; }
    public void setIsDeleted(boolean isDeleted) { this.isDeleted = isDeleted; }

    public Date getDeletedAt() { return deletedAt; }
    public void setDeletedAt(Date deletedAt) { this.deletedAt = deletedAt; }

    public String getDeletedBy() { return deletedBy; }
    public void setDeletedBy(String deletedBy) { this.deletedBy = deletedBy; }

    public List<String> getTestOrderIds() {
        return testOrderIds;
    }

    public void setTestOrderIds(List<String> testOrderIds) {
        this.testOrderIds = testOrderIds;
    }
}
