package com.md.basePlatform.domain.enums;

/**
 * 订单状态枚举。
 */
public enum OrderStatus {

    /** 待支付 */
    PENDING("待支付"),

    /** 已支付 */
    PAID("已支付"),

    /** 已发货 */
    SHIPPED("已发货"),

    /** 已完成 */
    COMPLETED("已完成"),

    /** 已取消 */
    CANCELLED("已取消");

    private final String description;

    OrderStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
