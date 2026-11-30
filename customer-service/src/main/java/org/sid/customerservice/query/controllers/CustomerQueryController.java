package org.sid.customerservice.query.controllers;

import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.sid.customerservice.commonapi.queries.GetAllCustomersQuery;
import org.sid.customerservice.commonapi.queries.GetCustomerByIdQuery;
import org.sid.customerservice.query.entities.Customer;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/customers/queries")
public class CustomerQueryController {

    private final QueryGateway queryGateway;

    public CustomerQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping("/all")
    public CompletableFuture<List<Customer>> getAllCustomers() {
        return queryGateway.query(
                new GetAllCustomersQuery(),
                ResponseTypes.multipleInstancesOf(Customer.class)
        );
    }

    @GetMapping("/byId/{id}")
    public CompletableFuture<Customer> getCustomerById(@PathVariable String id) {
        return queryGateway.query(
                new GetCustomerByIdQuery(id),
                ResponseTypes.instanceOf(Customer.class)
        );
    }
}
