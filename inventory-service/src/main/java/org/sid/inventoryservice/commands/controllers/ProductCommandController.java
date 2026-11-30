package org.sid.inventoryservice.commands.controllers;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.sid.inventoryservice.commonapi.commands.ChangeProductStatusCommand;
import org.sid.inventoryservice.commonapi.commands.CreateProductCommand;
import org.sid.inventoryservice.commonapi.commands.UpdateProductStockCommand;
import org.sid.inventoryservice.commonapi.dtos.CreateProductRequestDTO;
import org.sid.inventoryservice.commonapi.dtos.UpdateStockRequestDTO;
import org.sid.inventoryservice.commonapi.enums.ProductStatus;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/products/commands")
public class ProductCommandController {

    private final CommandGateway commandGateway;

    public ProductCommandController(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    @PostMapping("/create")
    public CompletableFuture<String> createProduct(@RequestBody CreateProductRequestDTO request) {
        String productId = UUID.randomUUID().toString();
        return commandGateway.send(new CreateProductCommand(
                productId,
                request.getName(),
                request.getPrice(),
                request.getStockQuantity(),
                request.getStatus(),
                request.getCategoryId()
        ));
    }

    @PutMapping("/updateStock")
    public CompletableFuture<String> updateStock(@RequestBody UpdateStockRequestDTO request) {
        return commandGateway.send(new UpdateProductStockCommand(
                request.getProductId(),
                request.getQuantity()
        ));
    }

    @PutMapping("/changeStatus/{id}")
    public CompletableFuture<String> changeStatus(@PathVariable String id, @RequestParam ProductStatus status) {
        return commandGateway.send(new ChangeProductStatusCommand(id, status));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleException(Exception exception) {
        return new ResponseEntity<>(exception.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
