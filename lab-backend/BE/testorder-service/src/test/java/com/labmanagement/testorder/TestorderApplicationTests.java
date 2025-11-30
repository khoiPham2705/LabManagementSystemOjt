package com.labmanagement.testorder;

import com.labmanagement.testorder.repository.TestOrderRepository; // Repository cần Mock
import com.labmanagement.testorder.service.PatientServiceClient; // Client Microservice cần Mock
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean; // 💡 Cần import này
import org.junit.jupiter.api.Disabled;

// Giả định lớp cấu hình chính của bạn là TestOrderApplication
// Nếu tên lớp chính là TestOrderApplication.java, Spring sẽ tự động tìm thấy nó.
@SpringBootTest 
@Disabled
class TestorderApplicationTests {
    
    // 1. MOCK PatientServiceClient: Ngăn Spring cố gắng gọi WebClient và Eureka.
    @MockBean
    private PatientServiceClient patientServiceClient;

    // 2. MOCK TestOrderRepository: Ngăn Spring cố gắng kết nối Database MongoDB thật.
    // Điều này thường cần thiết trong các bài kiểm thử ngữ cảnh (context tests).
    @MockBean
    private TestOrderRepository testOrderRepository;

    @Test
    void contextLoads() {
        // Kiểm tra xem ngữ cảnh Spring có tải thành công không.
    }
}