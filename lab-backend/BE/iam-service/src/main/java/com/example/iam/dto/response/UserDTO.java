package com.example.iam.dto.response;

import com.example.iam.model.User.Gender;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserDTO {
    private String id;
    private String fullName;
    private String email;
    private String identifyNumber;
    private String phoneNumber;
    private Gender gender;
    private RoleDTO role;
    private LocalDateTime lastLoginAt;
    private List<String> privilegeCodes;
}