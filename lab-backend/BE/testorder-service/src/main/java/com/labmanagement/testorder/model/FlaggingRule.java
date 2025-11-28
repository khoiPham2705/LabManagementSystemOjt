package com.labmanagement.testorder.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@NoArgsConstructor
@Document(collection = "flagging_rules")
@Schema(description = "Stores business rules (thresholds) for flagging results (SRS 2.6)")
public class FlaggingRule {

    @Id
    private String id;

    private String testCatalogueId;

    @Indexed(unique = true)
    @Schema(description = "Test Type code (must match OBX-3)", example = "WBC")
    private String testType; 

    private String gender;

    @Schema(description = "Lower threshold (minimum value)", example = "4.0")
    private Double lowThreshold;

    @Schema(description = "Upper threshold (maximum value)", example = "10.0")
    private Double highThreshold;

    @Schema(description = "Flag for Low results", example = "L")
    private String lowFlag = "L";

    @Schema(description = "Flag for High results", example = "H")
    private String highFlag = "H";
    
    @Schema(description = "Flag for Normal results", example = "N")
    private String normalFlag = "N";

    @Schema(description = "Indicates if this rule is currently active", example = "true")
    private boolean active = true;
    
   
}