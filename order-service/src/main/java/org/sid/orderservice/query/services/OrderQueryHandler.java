package org.sid.orderservice.query.services;

import org.axonframework.queryhandling.QueryHandler;
import org.sid.orderservice.commonapi.queries.GetAllOrdersQuery;
import org.sid.orderservice.commonapi.queries.GetOrderByIdQuery;
import org.sid.orderservice.commonapi.queries.GetOrdersByCustomerIdQuery;
import org.sid.orderservice.query.entities.Order;
import org.sid.orderservice.query.repositories.OrderRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderQueryHandler {

    private final OrderRepository orderRepository;

    public OrderQueryHandler(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @QueryHandler
    public List<Order> handle(GetAllOrdersQuery query) {
        return orderRepository.findAll();
    }

    @QueryHandler
    public Order handle(GetOrderByIdQuery query) {
        return orderRepository.findById(query.getId())
                .orElseThrow(() -> new RuntimeException("Commande introuvable avec l'ID : " + query.getId()));
    }

    @QueryHandler
    public List<Order> handle(GetOrdersByCustomerIdQuery query) {
        return orderRepository.findByCustomerId(query.getCustomerId());
    }
}
