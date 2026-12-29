package com.kpopticketing.model.enums;

/** Metode pembayaran simulasi. */
public enum PaymentMethod {
    TRANSFER_BANK("Transfer Bank"),
    E_WALLET("E-Wallet");

    private final String label;

    PaymentMethod(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
