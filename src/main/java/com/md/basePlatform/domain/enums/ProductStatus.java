package com.md.basePlatform.domain.enums;

/**
 * 商品状态枚举。
 */
public enum ProductStatus {

    /** 在售 */
    ON_SALE("在售"),

    /** 下架 */
    OFF_SHELF("下架"),

    /** 缺货 */
    OUT_OF_STOCK("缺货");

    private final String description;

    ProductStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
