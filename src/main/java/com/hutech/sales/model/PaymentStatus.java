package com.hutech.sales.model;

public enum PaymentStatus {
    UNPAID("Chưa thanh toán", "bg-warning text-dark"),
    PAID("Đã thanh toán", "bg-success"),
    REFUNDED("Đã hoàn tiền", "bg-secondary");

    private final String displayName;
    private final String badgeClass;

    PaymentStatus(String displayName, String badgeClass) {
        this.displayName = displayName;
        this.badgeClass = badgeClass;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getBadgeClass() {
        return badgeClass;
    }
}
