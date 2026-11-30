package org.sid.orderservice.query.repositories;

import org.sid.orderservice.query.entities.OrderLineItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderLineItemRepository extends JpaRepository<OrderLineItem, String> {
}
