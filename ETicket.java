package com.kpopticketing.model.entity;

public class ETicket {

    private final int orderId;
    private final String ticketCode;
    private final String status;

    public ETicket(int orderId, String ticketCode, String status) {
        this.orderId = orderId;
        this.ticketCode = ticketCode;
        this.status = status;
    }

    public int getOrderId() { return orderId; }
    public String getTicketCode() { return ticketCode; }
    public String getStatus() { return status; }
}
