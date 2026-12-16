package com.astrix.orderflow.order.service;

import com.astrix.orderflow.events.OrderCreatedEvent;
import com.astrix.orderflow.order.domain.*;
import com.astrix.orderflow.order.repository.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.*;

/** Creates order state and outbox event atomically; supports customer-scoped idempotency. */
@Service
public class OrderService {
    private final OrderRepository orders;
    private final OrderLineRepository lines;
    private final OutboxRepository outbox;
    private final ObjectMapper mapper;

    public OrderService(OrderRepository orders, OrderLineRepository lines,
                        OutboxRepository outbox, ObjectMapper mapper) {
        this.orders = orders;
        this.lines = lines;
        this.outbox = outbox;
        this.mapper = mapper;
    }

    @Transactional
    public CustomerOrder create(UUID customerId, String key, List<Item> items) {
        if (items == null || items.isEmpty()) throw new IllegalArgumentException("An order must contain at least one item");
        if (items.stream().anyMatch(item -> item.quantity() <= 0)) throw new IllegalArgumentException("Quantity must be positive");
        var existing = orders.findByCustomerIdAndIdempotencyKey(customerId, key);
        if (existing.isPresent()) return existing.get();

        CustomerOrder order = orders.save(new CustomerOrder(customerId, key));
        var eventItems = items.stream().map(item -> new OrderCreatedEvent.Item(item.productId(), item.quantity())).toList();
        items.forEach(item -> lines.save(new OrderLine(order.getId(), item.productId(), item.quantity())));
        try {
            var event = new OrderCreatedEvent(UUID.randomUUID(), order.getId(), eventItems, Instant.now());
            outbox.save(new OutboxEvent(event.eventId(), order.getId(), "ORDER_CREATED", mapper.writeValueAsString(event)));
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Unable to serialize order event", exception);
        }
        return order;
    }

    @Transactional(readOnly = true)
    public CustomerOrder get(UUID id) {
        return orders.findById(id).orElseThrow(() -> new NoSuchElementException("Order not found"));
    }

    @Transactional
    public void inventoryReserved(UUID id) { get(id).setStatus(OrderStatus.INVENTORY_RESERVED); }

    @Transactional
    public void inventoryRejected(UUID id) { get(id).setStatus(OrderStatus.INVENTORY_REJECTED); }

    @Transactional
    public void paymentAuthorized(UUID id) {
        CustomerOrder order = get(id);
        if (order.getStatus() != OrderStatus.INVENTORY_RESERVED) {
            throw new IllegalStateException("Payment authorization is only valid after inventory reservation");
        }
        order.setStatus(OrderStatus.PAID);
    }

    @Transactional
    public void paymentDeclined(UUID id) {
        CustomerOrder order = get(id);
        if (order.getStatus() != OrderStatus.INVENTORY_RESERVED) {
            throw new IllegalStateException("Payment decline is only valid after inventory reservation");
        }
        order.setStatus(OrderStatus.PAYMENT_FAILED);
    }

    public record Item(UUID productId, int quantity) { }
}