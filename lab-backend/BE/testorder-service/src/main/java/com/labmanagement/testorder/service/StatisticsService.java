package com.labmanagement.testorder.service;

import com.labmanagement.testorder.dto.DashboardStatsDTO;
import com.labmanagement.testorder.repository.TestOrderRepository;
import com.labmanagement.testorder.repository.TestResultRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class StatisticsService {

    private final TestOrderRepository testOrderRepository;
    private final TestResultRepository testResultRepository;

    public StatisticsService(TestOrderRepository testOrderRepository, TestResultRepository testResultRepository) {
        this.testOrderRepository = testOrderRepository;
        this.testResultRepository = testResultRepository;
    }

    public DashboardStatsDTO getDashboardStats() {
   
        long total = testOrderRepository.countByIsDeletedFalse();
        long pending = testOrderRepository.countByStatusAndIsDeletedFalse("Pending");
        long processing = testOrderRepository.countByStatusAndIsDeletedFalse("Processing");
        long completed = testOrderRepository.countByStatusAndIsDeletedFalse("Completed"); 

  
        long reviewed = testOrderRepository.countByStatusAndIsDeletedFalse("Reviewed");
        completed +=reviewed ;

      
        long totalRes = testResultRepository.count();
        long abnormal = testResultRepository.countByFlagNot("N");

        Map<String, Long> chartData = new LinkedHashMap<>();
        LocalDate today = LocalDate.now();

   
        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            
       
            Date start = Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant());
            Date end = Date.from(date.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant());

            long count = testOrderRepository.countByCreatedAtBetweenAndIsDeletedFalse(start, end);
            
         
            chartData.put(date.toString(), count);
        }

        return DashboardStatsDTO.builder()
                .totalOrders(total)
                .pendingOrders(pending)
                .processingOrders(processing)
                .completedOrders(completed)
                .totalResults(totalRes)
                .abnormalResults(abnormal)
                .ordersLast7Days(chartData)
                .build();
    }
}