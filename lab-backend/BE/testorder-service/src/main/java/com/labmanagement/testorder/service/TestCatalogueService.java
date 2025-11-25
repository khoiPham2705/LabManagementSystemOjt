package com.labmanagement.testorder.service;

import com.labmanagement.testorder.model.TestCatalogue;
import com.labmanagement.testorder.repository.TestCatalogueRepository;
import com.labmanagement.testorder.dto.TestCatalogueDTO;
// Giả định bạn có AuditService trong cùng service (testorder-service)
// import com.labmanagement.testorder.service.AuditService; 
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TestCatalogueService {

    private final TestCatalogueRepository catalogueRepository;
   

    // Sử dụng Constructor Injection
    public TestCatalogueService(TestCatalogueRepository catalogueRepository) {
        this.catalogueRepository = catalogueRepository;
    }

    // =========================================================================
    // 💡 LOGIC MỚI: TẠO MÃ TỰ ĐỘNG
    // =========================================================================
    
    /**
     * Tạo mã Test Catalogue Code (TC-XXX) tự động tăng.
     */
    public String generateNextCatalogueCode() {
        Optional<TestCatalogue> latest = catalogueRepository.findTopByOrderByTestCodeDesc();
        String prefix = "TC-"; 
        int nextNumber = 1;
        
        if (latest.isPresent() && latest.get().getTestCode() != null) {
            String code = latest.get().getTestCode();
            if (code.startsWith(prefix)) {
                try {
                    String numberPart = code.substring(prefix.length());
                    nextNumber = Integer.parseInt(numberPart) + 1;
                } catch (NumberFormatException ignored) {

                }
            }
        }
        return String.format("%s%03d", prefix, nextNumber); 
    }

    // =========================================================================
    // CRUD LOGIC
    // =========================================================================

    /**
     * Lấy tất cả các loại xét nghiệm đang hoạt động (cho UI dropdown).
     */
    @Transactional(readOnly = true)
    public List<TestCatalogue> getAllActiveTests() {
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
        
       
    }
}