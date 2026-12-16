package com.astrix.orderflow.order.messaging;

import com.astrix.orderflow.events.PaymentAuthorizedEvent;
import com.astrix.orderflow.events.PaymentDeclinedEvent;
import com.astrix.orderflow.order.service.OrderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/** Applies payment outcomes to the order aggregate. */
@Component
public class PaymentResultListener {
    private final ObjectMapper mapper;
    private final OrderService orders;

    public PaymentResultListener(ObjectMapper mapper, OrderService orders) {
        this.mapper = mapper;
        this.orders = orders;
    }

    @KafkaListener(topics = "payment.authorized", groupId = "order-service")
    public void authorized(String json) throws Exception {
        orders.paymentAuthorized(mapper.readValue(json, PaymentAuthorizedEvent.class).orderId());
    }

    @KafkaListener(topics = "payment.declined", groupId = "order-service")
    public void declined(String json) throws Exception {
        orders.paymentDeclined(mapper.readValue(json, PaymentDeclinedEvent.class).orderId());
    }
}