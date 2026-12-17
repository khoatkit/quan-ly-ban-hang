package com.hutech.sales.model;

import java.util.EnumSet;
import java.util.Set;

/**
 * Vòng đời trạng thái đơn hàng kèm quy tắc chuyển trạng thái hợp lệ.
 */
public enum OrderStatus {
    PENDING("Chờ xác nhận", "bg-warning text-dark"),
    CONFIRMED("Đã xác nhận", "bg-info text-dark"),
    SHIPPING("Đang giao hàng", "bg-primary"),
    COMPLETED("Hoàn thành", "bg-success"),
    CANCELLED("Đã hủy", "bg-danger");

    private final String displayName;
    private final String badgeClass;

    OrderStatus(String displayName, String badgeClass) {
        this.displayName = displayName;
        this.badgeClass = badgeClass;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getBadgeClass() {
        return badgeClass;
    }

    /**
     * Kiểm tra chuyển trạng thái từ trạng thái hiện tại sang trạng thái đích có hợp lệ không.
     */
    public boolean canTransitionTo(OrderStatus target) {
        if (target == null || target == this) {
            return false;
        }
        return getAllowedNextStatuses().contains(target);
    }

    public Set<OrderStatus> getAllowedNextStatuses() {
        return switch (this) {
            case PENDING -> EnumSet.of(CONFIRMED, CANCELLED);
            case CONFIRMED -> EnumSet.of(SHIPPING, COMPLETED, CANCELLED);
            case SHIPPING -> EnumSet.of(COMPLETED, CANCELLED);
            case COMPLETED, CANCELLED -> EnumSet.noneOf(OrderStatus.class);
        };
    }
}
