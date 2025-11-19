package com.labmanagement.testorder.dto;

import lombok.Builder;
import lombok.Data;
import java.util.Map;

@Data
@Builder
public class DashboardStatsDTO {

    private long totalOrders;
    private long pendingOrders;
    private long processingOrders;
    private long completedOrders;

    private long totalResults;
    private long abnormalResults;


    private Map<String, Long> ordersLast7Days;
}