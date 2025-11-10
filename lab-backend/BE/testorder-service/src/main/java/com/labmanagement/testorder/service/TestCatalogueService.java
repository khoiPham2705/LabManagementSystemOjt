package com.labmanagement.testorder.service;

import com.labmanagement.testorder.model.TestCatalogue;
import com.labmanagement.testorder.repository.TestCatalogueRepository;
import com.labmanagement.testorder.dto.TestCatalogueDTO;
// Giả định bạn có AuditService trong cùng service (testorder-service)
// import com.labmanagement.testorder.service.AuditService; 
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class TestCatalogueService {

    private final TestCatalogueRepository catalogueRepository;
    private final AuditService auditService; // 💡 Ghi chú: Cần Inject AuditService

    // Sử dụng Constructor Injection
    public TestCatalogueService(TestCatalogueRepository catalogueRepository, AuditService auditService) {
        this.catalogueRepository = catalogueRepository;
        this.auditService = auditService;
    }

    // =========================================================================
    // 💡 LOGIC MỚI: TẠO MÃ TỰ ĐỘNG
    // =========================================================================
    
    /**
     * Tạo mã Test Catalogue Code (TC-XXX) tự động tăng.
     */
    public String generateNextCatalogueCode() {
        // Tìm bản ghi cuối cùng dựa trên 'testCode'
        Optional<TestCatalogue> latest = catalogueRepository.findTopByOrderByTestCodeDesc();
        String prefix = "TC-"; // Tiền tố cho Test Catalogue
        int nextNumber = 1;
        
        if (latest.isPresent() && latest.get().getTestCode() != null) {
            try {
                String latestCode = latest.get().getTestCode();
                String numberPart = latestCode.replace(prefix, "");
                nextNumber = Integer.parseInt(numberPart) + 1;
            } catch (NumberFormatException ignored) {
                // Bỏ qua nếu mã cũ không đúng định dạng, bắt đầu lại từ 1
            }
        }
        // Format mã mới (ví dụ: TC-001)
        return String.format("%s%03d", prefix, nextNumber); 
    }

    // =========================================================================
    // CRUD LOGIC
    // =========================================================================

    /**
     * Lấy tất cả các loại xét nghiệm đang hoạt động (cho UI dropdown).
     */
    public List<TestCatalogue> getAllActiveTests() {
        auditService.recordAccess("test-catalogue", "system", "view_list", "Fetched active test catalogue");
        return catalogueRepository.findAllByActiveTrue();
    }

    /**
     * Tạo một loại xét nghiệm mới (Đã cập nhật).
     */
    public TestCatalogue createTest(TestCatalogueDTO dto, String userId) {
        
        // Kiểm tra xem tên (fullName) đã tồn tại chưa
        if (catalogueRepository.findByFullNameAndActiveTrue(dto.getFullName()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, 
                "A test with the name '" + dto.getFullName() + "' already exists.");
        }
        
        // 💡 THAY ĐỔI: Tạo mã code tự động
        String newTestCode = generateNextCatalogueCode();
        
        TestCatalogue catalogue = new TestCatalogue();
        catalogue.setTestCode(newTestCode); // Gán mã mới
        catalogue.setFullName(dto.getFullName());
        catalogue.setAbbreviation(dto.getAbbreviation());
        catalogue.setDescription(dto.getDescription());
        catalogue.setUnitOfMeasure(dto.getUnitOfMeasure());
        catalogue.setActive(dto.isActive());
        
        TestCatalogue savedCatalogue = catalogueRepository.save(catalogue);
        
        auditService.recordAccess("test-catalogue-admin", userId, "create_catalogue",
                "Created new test type: " + savedCatalogue.getTestCode() + " (" + savedCatalogue.getFullName() + ")");
                
        return savedCatalogue;
    }

    /**
     * Xóa một loại xét nghiệm (Hard delete).
     */
    public void deleteTest(String id, String userId) {
        TestCatalogue catalogue = catalogueRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Test catalogue entry not found"));
        
        // (Tùy chọn: Triển khai soft delete nếu cần)
        catalogueRepository.delete(catalogue);
        
        auditService.recordAccess("test-catalogue-admin", userId, "delete_catalogue",
                "Deleted test type: " + catalogue.getTestCode() + " (ID: " + id + ")");
    }
}