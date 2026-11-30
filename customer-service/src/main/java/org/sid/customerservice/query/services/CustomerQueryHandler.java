package org.sid.customerservice.query.services;

import org.axonframework.queryhandling.QueryHandler;
import org.sid.customerservice.commonapi.queries.GetAllCustomersQuery;
import org.sid.customerservice.commonapi.queries.GetCustomerByIdQuery;
import org.sid.customerservice.query.entities.Customer;
import org.sid.customerservice.query.repositories.CustomerRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerQueryHandler {

    private final CustomerRepository customerRepository;

    public CustomerQueryHandler(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @QueryHandler
    public List<Customer> handle(GetAllCustomersQuery query) {
        return customerRepository.findAll();
    }

    @QueryHandler
    public Customer handle(GetCustomerByIdQuery query) {
        return customerRepository.findById(query.getId())
                .orElseThrow(() -> new RuntimeException("Client introuvable avec l'ID : " + query.getId()));
    }
}
