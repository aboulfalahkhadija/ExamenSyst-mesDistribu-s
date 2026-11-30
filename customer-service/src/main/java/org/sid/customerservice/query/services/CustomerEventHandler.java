package org.sid.customerservice.query.services;

import lombok.extern.slf4j.Slf4j;
import org.axonframework.eventhandling.EventHandler;
import org.sid.customerservice.commonapi.events.CustomerCreatedEvent;
import org.sid.customerservice.commonapi.events.CustomerUpdatedEvent;
import org.sid.customerservice.query.entities.Customer;
import org.sid.customerservice.query.repositories.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@Slf4j
public class CustomerEventHandler {

    private final CustomerRepository customerRepository;

    public CustomerEventHandler(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @EventHandler
    public void on(CustomerCreatedEvent event) {
        log.info("Handling CustomerCreatedEvent for ID: {}", event.getId());
        Customer customer = Customer.builder()
                .id(event.getId())
                .name(event.getName())
                .address(event.getAddress())
                .email(event.getEmail())
                .phone(event.getPhone())
                .build();
        customerRepository.save(customer);
    }

    @EventHandler
    public void on(CustomerUpdatedEvent event) {
        log.info("Handling CustomerUpdatedEvent for ID: {}", event.getId());
        customerRepository.findById(event.getId()).ifPresent(customer -> {
            customer.setName(event.getName());
            customer.setAddress(event.getAddress());
            customer.setEmail(event.getEmail());
            customer.setPhone(event.getPhone());
            customerRepository.save(customer);
        });
    }
}
