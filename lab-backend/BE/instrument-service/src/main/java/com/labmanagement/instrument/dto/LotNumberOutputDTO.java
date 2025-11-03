package com.labmanagement.instrument.dto;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LotNumberOutputDTO {
    private String id;
    private String lotNumber;
}
