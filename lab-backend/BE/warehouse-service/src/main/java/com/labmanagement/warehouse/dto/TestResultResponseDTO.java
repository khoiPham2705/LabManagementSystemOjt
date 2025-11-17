package com.labmanagement.warehouse.dto;
import java.util.Date;
import java.util.*;
import lombok.Data;

@Data
public class TestResultResponseDTO {

 private List<ReagentConsumedDTO> reagentsUsed = new ArrayList<>();


private String resultId;
private String resultCode;
private String orderCode;
private String testType;
private Date processedAt;
}
