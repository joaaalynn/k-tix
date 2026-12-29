package com.kpopticketing.model.entity;

import com.kpopticketing.model.enums.OrderStatus;

public class Order {

    private final int id;
    private final int userId;
    private final int ticketCategoryId;
    private final int quantity;
    private final double totalAmount;
    private final OrderStatus status;
    private final boolean pastDeadline;

    /**
     * @param pastDeadline true jika batas pembayaran sudah lewat, menurut
     *                     jam server database (bukan jam komputer pengguna)
     */
    public Order(int id, int userId, int ticketCategoryId, int quantity,
                 double totalAmount, OrderStatus status, boolean pastDeadline) {
        this.id = id;
        this.userId = userId;
        this.ticketCategoryId = ticketCategoryId;
        this.quantity = quantity;
        this.totalAmount = totalAmount;
        this.status = status;
        this.pastDeadline = pastDeadline;
    }

    public int getId() { return id; }
    public int getUserId() { return userId; }
    public int getTicketCategoryId() { return ticketCategoryId; }
    public int getQuantity() { return quantity; }
    public double getTotalAmount() { return totalAmount; }
    public OrderStatus getStatus() { return status; }
    public boolean isPastDeadline() { return pastDeadline; }
}
