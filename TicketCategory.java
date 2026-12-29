package com.kpopticketing.model.entity;

public class TicketCategory {

    private final int id;
    private final int concertId;
    private final String categoryName;
    private final double price;
    private final int quota;

    public TicketCategory(int id, int concertId, String categoryName,
                          double price, int quota) {
        this.id = id;
        this.concertId = concertId;
        this.categoryName = categoryName;
        this.price = price;
        this.quota = quota;
    }

    public int getId() { return id; }
    public int getConcertId() { return concertId; }
    public String getCategoryName() { return categoryName; }
    public double getPrice() { return price; }
    public int getQuota() { return quota; }

    @Override
    public String toString() {
        return categoryName;
    }
}
