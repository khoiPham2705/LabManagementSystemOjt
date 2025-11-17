package com.labmanagement.warehouse.util;

import java.util.List;


public class UnitConverter {

    private static final String BASE_UNIT = "ml";
    
    private static final double ML_TO_ML_FACTOR = 1.0;
    private static final double UL_TO_ML_FACTOR = 0.001; 

    private static final List<String> VALID_UNITS = List.of(BASE_UNIT, "µL");

    public static double convertToBaseUnit(double quantity, String unitOfMeasure) {
        if (unitOfMeasure == null) {
            throw new IllegalArgumentException("Unit of measure cannot be null.");
        }
        
        String standardizedUnit = unitOfMeasure.toLowerCase();
        
        if (BASE_UNIT.toLowerCase().equals(standardizedUnit)) {
            return quantity * ML_TO_ML_FACTOR;
        } 
        
        if ("µl".equals(standardizedUnit)) {
            return quantity * UL_TO_ML_FACTOR;
        }

        if (!VALID_UNITS.contains(unitOfMeasure)) {
            throw new IllegalArgumentException("Unsupported unit of measure: " + unitOfMeasure);
        }
        throw new IllegalStateException("Missing conversion logic for unit: " + unitOfMeasure);
    }
}