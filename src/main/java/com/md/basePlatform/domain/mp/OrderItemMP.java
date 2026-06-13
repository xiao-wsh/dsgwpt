package com.md.basePlatform.domain.mp;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;

/**
 * 订单项实体（MyBatis Plus）。
 */
@Data
@TableName("t_order_item")
public class OrderItemMP {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 订单 ID */
    private Long orderId;

    /** 商品 ID（快照） */
    private Long productId;

    /** 商品名称（快照） */
    private String productName;

    /** 商品单价（快照） */
    private BigDecimal productPrice;

    /** 数量 */
    private Integer quantity;

    /** 小计 */
    private BigDecimal subtotal;
}
