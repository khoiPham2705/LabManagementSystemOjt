package com.labmanagement.testorder.dto.gemini;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class GeminiResponse {
    private List<Candidate> candidates;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Candidate {
        private Content content;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Content {
        private List<Part> parts;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Part {
        private String text;
    }
    
 
    public String getResponseText() {
        if (candidates != null && !candidates.isEmpty() && 
            candidates.get(0).getContent() != null && 
            !candidates.get(0).getContent().getParts().isEmpty()) {
            return candidates.get(0).getContent().getParts().get(0).getText();
        }
        return "No response from AI";
    }

    // Thêm vào class GeminiResponse
public void setResponseText(String text) {
    if (candidates == null) {
        candidates = new java.util.ArrayList<>();
        Candidate candidate = new Candidate();
        candidate.setContent(new Content());
        candidate.getContent().setParts(new java.util.ArrayList<>());
        candidates.add(candidate);
    }

    Candidate firstCandidate = candidates.get(0);
    if (firstCandidate.getContent() == null) {
        firstCandidate.setContent(new Content());
    }
    if (firstCandidate.getContent().getParts() == null) {
        firstCandidate.getContent().setParts(new java.util.ArrayList<>());
    }
    if (firstCandidate.getContent().getParts().isEmpty()) {
        firstCandidate.getContent().getParts().add(new Part());
    }

    firstCandidate.getContent().getParts().get(0).setText(text);
}

}