package com.astrix.orderflow.order.domain;

/** Order lifecycle states across inventory and payment orchestration. */
public enum OrderStatus {
    PENDING_INVENTORY,
    INVENTORY_RESERVED,
    INVENTORY_REJECTED,
    PAID,
    PAYMENT_FAILED
}