package org.sid.analyticsservice.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderAnalyticsResult {
    private long orderCount;
    private double totalAmount;
    private long windowStart;
    private long windowEnd;
}
