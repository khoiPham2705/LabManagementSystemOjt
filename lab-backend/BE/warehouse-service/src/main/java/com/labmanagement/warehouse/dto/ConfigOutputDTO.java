package com.labmanagement.warehouse.dto;

import lombok.*;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConfigOutputDTO {

    private String id;

    private String name;

    private String description;

    private Instant createdAt;

    private Instant updatedAt;
}
