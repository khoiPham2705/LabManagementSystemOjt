package com.labmanagement.instrument.dto;
import lombok.Data;
import java.util.*;

@Data
public class InstrumentResponseDTO {
    private String id;
    private String name;
    private List<String> reagentIds;
}
