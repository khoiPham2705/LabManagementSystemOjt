package com.labmanagement.testorder.service;

import com.labmanagement.testorder.model.FlaggingRule;
import com.labmanagement.testorder.model.TestResult;
import com.labmanagement.testorder.repository.FlaggingRuleRepository;
import com.labmanagement.testorder.dto.FlaggingRuleDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.List;

@Service
public class FlaggingService {
    
    private final FlaggingRuleRepository ruleRepository;
    private final AuditService auditService; 

    @Autowired
    public FlaggingService(FlaggingRuleRepository ruleRepository, AuditService auditService) {
        this.ruleRepository = ruleRepository;
        this.auditService = auditService;
    }

   
    public void applyRules(TestResult result) {
        

        Optional<FlaggingRule> ruleOpt = ruleRepository.findByTestTypeAndActiveTrue(result.getTestType());
        
        if (ruleOpt.isEmpty()) {
            if (result.getFlag() == null && result.getInterpretation() != null) {
                 result.setFlag(result.getInterpretation()); 
            }
            return; 
        }
        
        FlaggingRule rule = ruleOpt.get();
        String calculatedFlag = rule.getNormalFlag(); 

        String standardRange = String.format("%.1f - %.1f", rule.getLowThreshold(), rule.getHighThreshold());
        result.setReferenceRange(standardRange);

        try {

            double resultValue = Double.parseDouble(result.getValue());

            if (resultValue < rule.getLowThreshold()) {
                calculatedFlag = rule.getLowFlag(); 
            } else if (resultValue > rule.getHighThreshold()) {
                calculatedFlag = rule.getHighFlag(); 
            }


            result.setFlag(calculatedFlag); 
            

            if (calculatedFlag != null && !calculatedFlag.equals(rule.getNormalFlag())) {
                auditService.recordAccess(
                    "flagging-service", 
                    "SYSTEM", 
                    "flag_applied",
                    String.format("Result %s (%s) flagged as %s. Value %s was outside range (%s-%s).", 
                        result.getResultCode(),
                        result.getTestType(),
                        calculatedFlag, 
                        resultValue, 
                        rule.getLowThreshold(), 
                        rule.getHighThreshold())
                );
            }
            
        } catch (NumberFormatException e) {

            result.setFlag(result.getInterpretation());
            
            auditService.recordAccess(
                "flagging-service", 
                "SYSTEM", 
                "flag_skipped",
                String.format("Result %s (%s) value '%s' is not numeric. Skipping range check.", 
                    result.getResultCode(), 
                    result.getTestType(),
                    result.getValue())
            );
        }
    }

   
    public List<FlaggingRule> getAllRules() {
        return ruleRepository.findAll();
    }

  
    public FlaggingRule createRule(FlaggingRuleDTO dto, String userId) {

        if (dto.isActive() && ruleRepository.findByTestTypeAndActiveTrue(dto.getTestType()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, 
                "An active rule for Test Type '" + dto.getTestType() + "' already exists.");
        }
        

        FlaggingRule rule = new FlaggingRule();
        rule.setTestType(dto.getTestType());
        rule.setLowThreshold(dto.getLowThreshold());
        rule.setHighThreshold(dto.getHighThreshold());
        rule.setLowFlag(dto.getLowFlag());
        rule.setHighFlag(dto.getHighFlag());
        rule.setNormalFlag(dto.getNormalFlag());
        rule.setActive(dto.isActive());
        
        FlaggingRule savedRule = ruleRepository.save(rule);
        
        auditService.recordAccess("flagging-admin", userId, "create_rule",
                "Created new flagging rule for: " + savedRule.getTestType());
                
        return savedRule;
    }

    
    public void deleteRule(String id, String userId) {
        FlaggingRule rule = ruleRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Rule not found with ID: " + id));
        
        // (Tùy chọn: Triển khai soft delete nếu cần)
        ruleRepository.delete(rule);
        
        auditService.recordAccess("flagging-admin", userId, "delete_rule",
                "Deleted flagging rule: " + rule.getTestType() + " (ID: " + id + ")");
    }
}