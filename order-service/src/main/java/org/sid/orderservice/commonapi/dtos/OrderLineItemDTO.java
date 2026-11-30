package org.sid.orderservice.commonapi.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderLineItemDTO {
    private String id;
    private String productId;
    private int quantity;
    private double unitPrice;
    private double discount;
}
