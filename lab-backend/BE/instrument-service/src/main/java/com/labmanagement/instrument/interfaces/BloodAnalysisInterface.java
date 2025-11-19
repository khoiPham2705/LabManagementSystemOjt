package com.labmanagement.instrument.interfaces;

import com.labmanagement.instrument.dto.BloodAnalysisInputDTO;
import com.labmanagement.instrument.dto.BloodAnalysisOutputDTO;

public interface BloodAnalysisInterface {
    BloodAnalysisOutputDTO recordBloodAnalysis(BloodAnalysisInputDTO inputDTO);
}
