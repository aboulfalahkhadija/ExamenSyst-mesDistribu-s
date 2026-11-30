package org.sid.inventoryservice.commands.controllers;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.sid.inventoryservice.commonapi.commands.CreateCategoryCommand;
import org.sid.inventoryservice.commonapi.dtos.CreateCategoryRequestDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/categories/commands")
public class CategoryCommandController {

    private final CommandGateway commandGateway;

    public CategoryCommandController(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    @PostMapping("/create")
    public CompletableFuture<String> createCategory(@RequestBody CreateCategoryRequestDTO request) {
        String categoryId = UUID.randomUUID().toString();
        return commandGateway.send(new CreateCategoryCommand(
                categoryId,
                request.getName(),
                request.getDescription()
        ));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleException(Exception exception) {
        return new ResponseEntity<>(exception.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
