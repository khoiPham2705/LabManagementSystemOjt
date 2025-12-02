package com.labmanagement.testorder.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.Hidden;
import lombok.Data;
import lombok.NoArgsConstructor;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;

import java.util.*;

@Document(collection = "testorders")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TestOrder {

    @Id
    @Hidden
    private String id;

    @Indexed
    private String orderCode; 


    @Indexed
    private String patientCode; 

    private String medicalRecordCode;


    private String patientName;
    private Date dateOfBirth;
    private int age;
    private String gender;
    
   
    

    private String status = "Pending"; 
    
    private List<String> testTypes = new ArrayList<>(); 
    

    private List<String> testResultIds = new ArrayList<>();

    private Boolean isReportSent = false; 
    private Date reportSentAt;


    
    // Audit Fields 
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String createdBy = "anonymous";

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @CreatedDate 
    private Date createdAt = new Date(); 

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String updatedBy;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @LastModifiedDate 
    private Date updatedAt = new Date(); 
    
   
    @Hidden
    private List<UpdateHistory> updateHistory = new ArrayList<>(); 
    

    private String runBy;
    private Date runAt;

    private List<CommentEntry> comments = new ArrayList<>();
    
    // Soft delete 
    @JsonProperty(value = "isDeleted", access = JsonProperty.Access.READ_ONLY)
    private boolean isDeleted = false;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Date deletedAt;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String deletedBy;


    // Nested Class 
    @Hidden
    public static class UpdateHistory {
        private String updatedBy;
        private Date updatedAt = new Date();
        private List<String> changedFields = new ArrayList<>();

        // Getters and Setters 
        public String getUpdatedBy() { return updatedBy; }
        public void setUpdatedBy(String updatedBy) { this.updatedBy = updatedBy; }

        public Date getUpdatedAt() { return updatedAt; }
        public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }

        public List<String> getChangedFields() { return changedFields; }
        public void setChangedFields(List<String> changedFields) { this.changedFields = changedFields; }
    }

    @Data 
    @NoArgsConstructor 
    public static class CommentEntry {
        private String commentId;
        private String parentId; 
        private String message;
        private String userId;    
        private Date createdAt;
    
   
        public CommentEntry(String message, String userId) {
            this.commentId = UUID.randomUUID().toString();
            this.parentId = null;
            this.message = message;
            this.userId = userId;
            this.createdAt = new Date();
        }
    

        public CommentEntry(String message, String userId, String parentId) {
            this.commentId = UUID.randomUUID().toString();
            this.parentId = parentId;
            this.message = message;
            this.userId = userId;
            this.createdAt = new Date();
        }


        public String getCommentId() {
            return commentId;
        }


        public String getParentId() {
            return parentId;
        }


        public String getMessage() {
            return message;
        }


        public String getUserId() {
            return userId;
        }


        public Date getCreatedAt() {
            return createdAt;
        }


        public void setCommentId(String commentId) {
            this.commentId = commentId;
        }


        public void setParentId(String parentId) {
            this.parentId = parentId;
        }


        public void setMessage(String message) {
            this.message = message;
        }


        public void setUserId(String userId) {
            this.userId = userId;
        }


        public void setCreatedAt(Date createdAt) {
            this.createdAt = createdAt;
        }

        
    }

    // ===============================================
    //              GETTERS AND SETTERS
    // ===============================================

    
    public String getId() { return id; }

    public void setId(String id) {
        this.id = id;
    }

    public String getPatientCode() { return patientCode; }
    public void setPatientCode(String patientCode) { this.patientCode = patientCode; }
    
    public String getOrderCode() { return orderCode; }
    public void setOrderCode(String orderCode) { this.orderCode = orderCode; }

    public String getMedicalRecordCode() { return medicalRecordCode; }
    public void setMedicalRecordCode(String medicalRecordCode) { this.medicalRecordCode = medicalRecordCode; }

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }

    public Date getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(Date dateOfBirth) { this.dateOfBirth = dateOfBirth; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public List<String> getTestTypes() { return testTypes; }
    public void setTestTypes(List<String> testTypes) { this.testTypes = testTypes; }

    

    public void setTestResultIds(List<String> testResultIds) {
        this.testResultIds = testResultIds;
    }


    
  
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
    
    public String getRunBy() { return runBy; }
    public void setRunBy(String runBy) { this.runBy = runBy; }

    public Date getRunAt() { return runAt; }
    public void setRunAt(Date runAt) { this.runAt = runAt; }

    public boolean getIsDeleted() { return isDeleted; }
    public void setIsDeleted(boolean isDeleted) { this.isDeleted = isDeleted; }

    public Date getDeletedAt() { return deletedAt; }
    public void setDeletedAt(Date deletedAt) { this.deletedAt = deletedAt; }

    public String getDeletedBy() { return deletedBy; }
    public void setDeletedBy(String deletedBy) { this.deletedBy = deletedBy; }

    public List<String> getTestResultIds() {
        return testResultIds;
    }

    public List<CommentEntry> getComments() {
        return comments;
    }

    public void setComments(List<CommentEntry> comments) {
        this.comments = comments;
    }

    public Boolean getIsReportSent() {
        return isReportSent;
    }

    public void setIsReportSent(Boolean isReportSent) {
        this.isReportSent = isReportSent;
    }

    public Date getReportSentAt() {
        return reportSentAt;
    }

    public void setReportSentAt(Date reportSentAt) {
        this.reportSentAt = reportSentAt;
    }

    

    
}