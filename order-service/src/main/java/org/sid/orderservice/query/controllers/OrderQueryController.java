package org.sid.orderservice.query.controllers;

import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.sid.orderservice.commonapi.queries.GetAllOrdersQuery;
import org.sid.orderservice.commonapi.queries.GetOrderByIdQuery;
import org.sid.orderservice.commonapi.queries.GetOrdersByCustomerIdQuery;
import org.sid.orderservice.query.entities.Order;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/orders/queries")
public class OrderQueryController {

    private final QueryGateway queryGateway;

    public OrderQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping("/all")
    public CompletableFuture<List<Order>> getAllOrders() {
        return queryGateway.query(
                new GetAllOrdersQuery(),
                ResponseTypes.multipleInstancesOf(Order.class)
        );
    }

    @GetMapping("/byId/{id}")
    public CompletableFuture<Order> getOrderById(@PathVariable String id) {
        return queryGateway.query(
                new GetOrderByIdQuery(id),
                ResponseTypes.instanceOf(Order.class)
        );
    }

    @GetMapping("/byCustomer/{customerId}")
    public CompletableFuture<List<Order>> getOrdersByCustomerId(@PathVariable String customerId) {
        return queryGateway.query(
                new GetOrdersByCustomerIdQuery(customerId),
                ResponseTypes.multipleInstancesOf(Order.class)
        );
    }
}
