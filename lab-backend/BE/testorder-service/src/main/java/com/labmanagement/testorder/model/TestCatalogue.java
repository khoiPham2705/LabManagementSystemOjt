package com.labmanagement.testorder.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@NoArgsConstructor
@Document(collection = "test_catalogue")
@Schema(description = "Stores details about a valid test type supported by the lab.")
public class TestCatalogue {

    @Id
    private String id;

    @Indexed(unique = true)
    @Schema(description = "The unique code or abbreviation for the test (e.g., WBC, HGB)", example = "WBC")
    private String testCode;

    @Schema(description = "The full name of the test", example = "White Blood Cell Count")
    private String fullName;

    private String abbreviation;

    @Schema(description = "Brief description of the test's purpose")
    private String description;

    @Schema(description = "Standard unit of measure for the test result", example = "x10(3)/uL")
    private String unitOfMeasure;
    
    @Schema(description = "Indicates if the test is currently active", example = "true")
    private boolean active = true;
}
