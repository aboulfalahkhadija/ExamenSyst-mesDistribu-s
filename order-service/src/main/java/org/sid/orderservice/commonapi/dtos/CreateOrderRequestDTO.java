package org.sid.orderservice.commonapi.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateOrderRequestDTO {
    private String customerId;
    private Date deliveryDate;
    private String deliveryAddress;
    private List<OrderLineItemDTO> lineItems;
}
