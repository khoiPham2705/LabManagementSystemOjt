package com.labmanagement.instrument.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserOutputDTO {
    private String id;
    private String fullName;
    private String email;
}
