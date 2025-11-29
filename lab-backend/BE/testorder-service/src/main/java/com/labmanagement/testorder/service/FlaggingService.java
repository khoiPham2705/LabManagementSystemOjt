package com.labmanagement.testorder.service;

import com.labmanagement.testorder.dto.FlaggingRuleDTO;
import com.labmanagement.testorder.model.FlaggingRule;
import com.labmanagement.testorder.model.TestCatalogue;
import com.labmanagement.testorder.model.TestOrder;
import com.labmanagement.testorder.model.TestResult;
import com.labmanagement.testorder.repository.FlaggingRuleRepository;
import com.labmanagement.testorder.repository.TestCatalogueRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class FlaggingService {

    private final FlaggingRuleRepository ruleRepository;
    private final TestCatalogueRepository testCatalogueRepository;

    public void applyRules(TestResult result, TestOrder order) {
        String testTypeFromHl7 = result.getTestType();

        Optional<TestCatalogue> catalogueOpt = testCatalogueRepository.findByAbbreviationAndActiveTrue(testTypeFromHl7);

        if (catalogueOpt.isEmpty()) {
            return;
        }

        String catalogueId = catalogueOpt.get().getId();

        String gender = order.getGender();
        String normalizedGender = null;

        if ( gender != null) {
            if (gender.equalsIgnoreCase("Male")) {
                normalizedGender = "M";
            } else if (gender.equalsIgnoreCase("Female")) {
                normalizedGender = "F";
            } else {
                normalizedGender = gender.toUpperCase();
            }
        }
        Optional<FlaggingRule> ruleOpt = Optional.empty();

        if (normalizedGender != null) {
            ruleOpt = ruleRepository.findByTestCatalogueIdAndGenderAndActiveTrue(catalogueId, normalizedGender);
        }

        if (ruleOpt.isEmpty()) {
            ruleOpt = ruleRepository.findByTestCatalogueIdAndGenderIsNullAndActiveTrue(catalogueId);
        }

        if (ruleOpt.isPresent()) {
            FlaggingRule rule = ruleOpt.get();

            String standardRange = String.format("%.1f - %.1f", rule.getLowThreshold(), rule.getHighThreshold());
            result.setReferenceRange(standardRange);

            try {
                double resultValue = Double.parseDouble(result.getValue());
                String calculatedFlag = rule.getNormalFlag();

                if (resultValue < rule.getLowThreshold()) {
                    calculatedFlag = rule.getLowFlag();
                } else if (resultValue > rule.getHighThreshold()) {
                    calculatedFlag = rule.getHighFlag();
                }

                result.setFlag(calculatedFlag);

            } catch (NumberFormatException e) {
            }
        }
    }

    public List<FlaggingRule> getAllRules() {
        return ruleRepository.findAll();
    }

    public FlaggingRule createRule(FlaggingRuleDTO dto, String userId) {

        TestCatalogue catalogue = testCatalogueRepository.findByAbbreviationAndActiveTrue(dto.getTestType())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Test Type '" + dto.getTestType() + "' not found in Catalogue."));

        boolean exists;
        if (dto.getGender() != null) {
            exists = ruleRepository.findByTestCatalogueIdAndGenderAndActiveTrue(catalogue.getId(), dto.getGender())
                    .isPresent();
        } else {
            exists = ruleRepository.findByTestCatalogueIdAndGenderIsNullAndActiveTrue(catalogue.getId()).isPresent();
        }

        if (exists && dto.isActive()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Active rule already exists for this Test & Gender combination.");
        }

        FlaggingRule rule = new FlaggingRule();

        rule.setTestCatalogueId(catalogue.getId());
        rule.setGender(dto.getGender());
        rule.setLowThreshold(dto.getLowThreshold());
        rule.setHighThreshold(dto.getHighThreshold());
        rule.setLowFlag(dto.getLowFlag());
        rule.setHighFlag(dto.getHighFlag());
        rule.setNormalFlag(dto.getNormalFlag());
        rule.setActive(dto.isActive());

        return ruleRepository.save(rule);
    }

    public void deleteRule(String id, String userId) {
        FlaggingRule rule = ruleRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Rule not found with ID: " + id));
        ruleRepository.delete(rule);
    }
}