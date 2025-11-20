package com.labmanagement.testorder.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ReagentDetailDTO {
    private String id;
    private String name;
    private LotNumberObj lotNumber; 

    @Data
    @NoArgsConstructor
    public static class LotNumberObj {
        private String id;
        private String lotNumber; 
    }
}