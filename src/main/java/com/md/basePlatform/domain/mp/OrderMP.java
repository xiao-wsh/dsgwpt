package com.md.basePlatform.domain.mp;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单实体（MyBatis Plus）。
 */
@Data
@TableName("t_order")
public class OrderMP {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 订单号 */
    private String orderNo;

    /** 用户 ID */
    private Long userId;

    /** 总金额 */
    private BigDecimal totalAmount;

    /** 订单状态：PENDING / PAID / SHIPPED / COMPLETED / CANCELLED */
    private String status;

    /** 收货人 */
    private String receiverName;

    /** 收货电话 */
    private String receiverPhone;

    /** 收货地址 */
    private String receiverAddress;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    /** 逻辑删除 */
    @TableLogic
    private Integer deleted = 0;
}
