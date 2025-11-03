package com.labmanagement.instrument.dto;
import lombok.Builder;
import lombok.Data;


@Data
@Builder
public class CatalogNumberOutputDTO {
    private String id;
    private String catalogNumber;
}
