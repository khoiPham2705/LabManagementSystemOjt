package com.labmanagement.patient.model;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;
import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Document(collection = "patients")
public class Patient {

    @Id
    @Hidden
    private String id;

    @Hidden
    private String patientCode;

    @NotBlank(message = "Full name is required")
    private String fullName;

    @Schema(type = "string", example = "2005-05-14", format = "date")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private Date dateOfBirth;

    @NotBlank(message = "Gender is required")
    @Pattern(regexp = "^(Male|Female)$", message = "Gender must be Male or Female")
    private String gender;

    @Email(message = "Invalid email format")
    private String email;

    @Pattern(regexp = "^[0-9]{10,15}$", message = "Phone number must be 10–15 digits")
    private String phone;

    @NotBlank(message = "Address is required")
    private String address;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date lastTestDate;


    @Hidden
    private Boolean isDeleted = false;

    @Hidden
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date deletedAt;

    @Hidden
    private String deletedBy;

    @Hidden
    @CreatedDate
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @Hidden
    @LastModifiedDate
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    @Hidden
    private List<AccessLog> accessLog = new ArrayList<>();

    @Hidden
    public static class AccessLog {
        private String accessedBy;
        private Date accessedAt = new Date();
        private String action = "view"; // view, create, update, delete...

        public String getAccessedBy() { return accessedBy; }
        public void setAccessedBy(String accessedBy) { this.accessedBy = accessedBy; }

        public Date getAccessedAt() { return accessedAt; }
        public void setAccessedAt(Date accessedAt) { this.accessedAt = accessedAt; }

        public String getAction() { return action; }
        public void setAction(String action) { this.action = action; }
    }


    public Patient() {}

    public Patient(String fullName, Date dateOfBirth, String gender, String email, String phone, String address,
                   Date lastTestDate) {
        this.fullName = fullName;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.lastTestDate = lastTestDate;
    }

    // ===== Getters & Setters =====
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getPatientCode() {
        return patientCode;
    }

    public void setPatientCode(String patientCode) {
        this.patientCode = patientCode;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public Date getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(Date dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Date getLastTestDate() {
        return lastTestDate;
    }

    public void setLastTestDate(Date lastTestDate) {
        this.lastTestDate = lastTestDate;
    }

    public Boolean getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Boolean isDeleted) {
        this.isDeleted = isDeleted;
    }

    public Date getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(Date deletedAt) {
        this.deletedAt = deletedAt;
    }

    public String getDeletedBy() {
        return deletedBy;
    }

    public void setDeletedBy(String deletedBy) {
        this.deletedBy = deletedBy;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }
    public List<AccessLog> getAccessLog() { return accessLog; }
    public void setAccessLog(List<AccessLog> accessLog) { this.accessLog = accessLog; }
    
}
