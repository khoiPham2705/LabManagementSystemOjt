package com.example.iam.dto.response;

import java.time.LocalDateTime;
import java.util.List;

import com.example.iam.model.User.Gender;
import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserDTO {
    private String id;
    private String fullName;
    private String email;
    private String identifyNumber;
    private String phoneNumber;
    private Gender gender;
    private String dateOfBirth;
    private String address;
    private RoleDTO role;
    private LocalDateTime lastLoginAt;
    private List<String> privilegeCodes;
}