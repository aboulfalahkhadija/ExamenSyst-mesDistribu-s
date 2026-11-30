package org.sid.customerservice.commands.controllers;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.sid.customerservice.commonapi.commands.CreateCustomerCommand;
import org.sid.customerservice.commonapi.commands.UpdateCustomerCommand;
import org.sid.customerservice.commonapi.dtos.CreateCustomerRequestDTO;
import org.sid.customerservice.commonapi.dtos.UpdateCustomerRequestDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/customers/commands")
public class CustomerCommandController {

    private final CommandGateway commandGateway;

    public CustomerCommandController(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    @PostMapping("/create")
    public CompletableFuture<String> createCustomer(@RequestBody CreateCustomerRequestDTO request) {
        String customerId = UUID.randomUUID().toString();
        return commandGateway.send(new CreateCustomerCommand(
                customerId,
                request.getName(),
                request.getAddress(),
                request.getEmail(),
                request.getPhone()
        ));
    }

    @PutMapping("/update")
    public CompletableFuture<String> updateCustomer(@RequestBody UpdateCustomerRequestDTO request) {
        return commandGateway.send(new UpdateCustomerCommand(
                request.getId(),
                request.getName(),
                request.getAddress(),
                request.getEmail(),
                request.getPhone()
        ));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleException(Exception exception) {
        return new ResponseEntity<>(exception.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
