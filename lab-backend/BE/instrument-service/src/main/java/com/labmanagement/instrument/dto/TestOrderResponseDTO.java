package com.labmanagement.instrument.dto;

import lombok.Data;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

@Data
public class TestOrderResponseDTO {
   @JsonProperty("_id")
	private String orderId;
	private String orderCode;
	private List<String> testTypes;

}
