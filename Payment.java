package com.kpopticketing.model.entity;

import com.kpopticketing.model.enums.PaymentMethod;

public class Payment {

    private final int orderId;
    private final PaymentMethod method;
    private final String status;

    public Payment(int orderId, PaymentMethod method, String status) {
        this.orderId = orderId;
        this.method = method;
        this.status = status;
    }

    public int getOrderId() { return orderId; }
    public PaymentMethod getMethod() { return method; }
    public String getStatus() { return status; }
}
