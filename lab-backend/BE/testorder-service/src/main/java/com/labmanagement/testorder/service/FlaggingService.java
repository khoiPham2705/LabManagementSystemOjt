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

    // =========================================================================
    // MILESTONE 5: LOGIC SỬ DỤNG QUY TẮC (Áp dụng tự động)
    // =========================================================================

    /**
     * Áp dụng các quy tắc gắn cờ (flagging) lên kết quả xét nghiệm (SRS 3.5.2.5).
     * Hàm này được gọi bởi TestResultService.
     */
    public void applyRules(TestResult result) {
        
        // 1. Tìm quy tắc (rule) cho loại xét nghiệm (testType) này
        Optional<FlaggingRule> ruleOpt = ruleRepository.findByTestTypeAndActiveTrue(result.getTestType());
        
        if (ruleOpt.isEmpty()) {
            // Nếu không có quy tắc, sử dụng cờ (flag) gốc từ HL7 (nếu có)
            if (result.getFlag() == null && result.getInterpretation() != null) {
                 result.setFlag(result.getInterpretation()); // Dùng cờ "N", "H", "L" từ HL7
            }
            return; // Không có quy tắc nào để áp dụng
        }
        
        FlaggingRule rule = ruleOpt.get();
        String calculatedFlag = rule.getNormalFlag(); // Mặc định là Normal (N)

        try {
            // 2. Chuyển đổi giá trị (value) sang số để so sánh
            double resultValue = Double.parseDouble(result.getValue());
            
            // 3. So sánh với các ngưỡng (Thresholds)
            if (resultValue < rule.getLowThreshold()) {
                calculatedFlag = rule.getLowFlag(); // "L" (Low)
            } else if (resultValue > rule.getHighThreshold()) {
                calculatedFlag = rule.getHighFlag(); // "H" (High)
            }

            // 4. Cập nhật cờ (flag) trên TestResult Entity
            // (Đảm bảo TestResult.java có trường 'flag')
            result.setFlag(calculatedFlag); 
            
            // 5. Ghi log (Audit) nếu kết quả bị gắn cờ bất thường (SRS 3.5.2.5)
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
            // Xử lý nếu giá trị kết quả không phải là số (ví dụ: "Positive", "Negative")
            // Sử dụng cờ (flag) gốc từ HL7/Interpretation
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

    // =========================================================================
    // LOGIC QUẢN LÝ QUY TẮC (CRUD API)
    // =========================================================================

    /**
     * Lấy tất cả các quy tắc (Rules) đang có trong hệ thống.
     * (Được gọi bởi FlaggingRuleController)
     */
    public List<FlaggingRule> getAllRules() {
        return ruleRepository.findAll();
    }

    /**
     * Tạo một quy tắc gắn cờ (Flagging Rule) mới.
     * (Được gọi bởi FlaggingRuleController)
     */
    public FlaggingRule createRule(FlaggingRuleDTO dto, String userId) {
        // Kiểm tra xem quy tắc cho testType này đã tồn tại chưa
        // (Chúng ta cho phép nhiều quy tắc, nhưng chỉ 1 quy tắc "active")
        if (dto.isActive() && ruleRepository.findByTestTypeAndActiveTrue(dto.getTestType()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, 
                "An active rule for Test Type '" + dto.getTestType() + "' already exists.");
        }
        
        // Map DTO sang Entity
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

    /**
     * Xóa một quy tắc gắn cờ (Flagging Rule).
     * (Được gọi bởi FlaggingRuleController)
     */
    public void deleteRule(String id, String userId) {
        FlaggingRule rule = ruleRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Rule not found with ID: " + id));
        
        // (Tùy chọn: Triển khai soft delete nếu cần)
        ruleRepository.delete(rule);
        
        auditService.recordAccess("flagging-admin", userId, "delete_rule",
                "Deleted flagging rule: " + rule.getTestType() + " (ID: " + id + ")");
    }
}