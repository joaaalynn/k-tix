package com.kpopticketing.model.dto;

import com.kpopticketing.model.enums.OrderStatus;

/**
 * Data gabungan pesanan + konser + kategori + kode e-ticket untuk ditampilkan
 * di tabel riwayat dan halaman pembayaran.
 */
public class OrderSummary {

    private final int orderId;
    private final String concertName;
    private final String categoryName;
    private final double totalAmount;
    private final OrderStatus status;
    private final String ticketCode;      // null jika belum ada e-ticket
    private final int remainingSeconds;   // sisa waktu bayar menurut database

    public OrderSummary(int orderId, String concertName, String categoryName,
                        double totalAmount, OrderStatus status,
                        String ticketCode, int remainingSeconds) {
        this.orderId = orderId;
        this.concertName = concertName;
        this.categoryName = categoryName;
        this.totalAmount = totalAmount;
        this.status = status;
        this.ticketCode = ticketCode;
        this.remainingSeconds = remainingSeconds;
    }

    public int getOrderId() { return orderId; }
    public String getConcertName() { return concertName; }
    public String getCategoryName() { return categoryName; }
    public double getTotalAmount() { return totalAmount; }
    public OrderStatus getStatus() { return status; }
    public String getTicketCode() { return ticketCode; }
    public int getRemainingSeconds() { return remainingSeconds; }
}
