package org.sid.orderservice.commands.controllers;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.sid.orderservice.commonapi.commands.ChangeOrderStatusCommand;
import org.sid.orderservice.commonapi.commands.CreateOrderCommand;
import org.sid.orderservice.commonapi.dtos.CreateOrderRequestDTO;
import org.sid.orderservice.commonapi.dtos.OrderLineItemDTO;
import org.sid.orderservice.commonapi.dtos.UpdateOrderStatusRequestDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/orders/commands")
public class OrderCommandController {

    private final CommandGateway commandGateway;

    public OrderCommandController(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    @PostMapping("/create")
    public CompletableFuture<String> createOrder(@RequestBody CreateOrderRequestDTO request) {
        String orderId = UUID.randomUUID().toString();
        if (request.getLineItems() != null) {
            for (OrderLineItemDTO item : request.getLineItems()) {
                if (item.getId() == null || item.getId().isBlank()) {
                    item.setId(UUID.randomUUID().toString());
                }
            }
        }
        return commandGateway.send(new CreateOrderCommand(
                orderId,
                request.getCustomerId(),
                new Date(),
                request.getDeliveryDate(),
                request.getDeliveryAddress(),
                request.getLineItems()
        ));
    }

    @PutMapping("/changeStatus")
    public CompletableFuture<String> changeStatus(@RequestBody UpdateOrderStatusRequestDTO request) {
        return commandGateway.send(new ChangeOrderStatusCommand(
                request.getOrderId(),
                request.getStatus()
        ));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleException(Exception exception) {
        return new ResponseEntity<>(exception.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
