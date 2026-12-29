package com.kpopticketing.model.enums;

import java.util.Locale;

/** Status pesanan. Nilai di database memakai huruf kecil ("pending", dst.). */
public enum OrderStatus {
    PENDING, PAID, CANCELLED, EXPIRED;

    public String dbValue() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static OrderStatus fromDb(String value) {
        return valueOf(value.trim().toUpperCase(Locale.ROOT));
    }
}
