package com.hutech.sales.model;

public enum PaymentMethod {
    CASH("Tiền mặt (COD)"),
    BANK_TRANSFER("Chuyển khoản ngân hàng"),
    CARD("Thẻ ngân hàng / POS");

    private final String displayName;

    PaymentMethod(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
