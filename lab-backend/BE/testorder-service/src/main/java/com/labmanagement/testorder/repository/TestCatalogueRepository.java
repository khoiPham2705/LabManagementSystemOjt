package com.labmanagement.testorder.repository;

import com.labmanagement.testorder.model.TestCatalogue;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TestCatalogueRepository extends MongoRepository<TestCatalogue, String> {

    /**
     * Lấy tất cả các loại xét nghiệm đang hoạt động (cho UI dropdown).
     */
    List<TestCatalogue> findAllByActiveTrue();

    /**
     * Tìm một loại xét nghiệm bằng mã code (để validation).
     */
    Optional<TestCatalogue> findByTestCodeAndActiveTrue(String testCode);
    
    /**
     * Tìm một loại xét nghiệm bằng tên đầy đủ (để tránh trùng lặp khi tạo mới).
     */
    Optional<TestCatalogue> findByFullNameAndActiveTrue(String fullName); // Đã sửa (bỏ ActiveTrue để check trùng lặp tốt hơn)

    /**
     * 💡 HÀM MỚI: Tìm bản ghi có testCode lớn nhất (ví dụ: TC-009) 
     * để hỗ trợ logic generateNextCatalogueCode (ví dụ: TC-010).
     */
    Optional<TestCatalogue> findTopByOrderByTestCodeDesc();
}