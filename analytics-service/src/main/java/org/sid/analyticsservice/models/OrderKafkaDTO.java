package org.sid.analyticsservice.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderKafkaDTO {
    private String orderId;
    private String customerId;
    private double totalAmount;
    private Date orderDate;
    private String status;
}
