package com.md.basePlatform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.md.basePlatform.domain.mp.OrderItemMP;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 订单项 Mapper（MyBatis Plus）。
 */
@Mapper
public interface OrderItemMapper extends BaseMapper<OrderItemMP> {

    /**
     * 根据订单 ID 查询订单项列表。
     *
     * @param orderId 订单 ID
     * @return 订单项列表
     */
    @Select("SELECT * FROM t_order_item WHERE order_id = #{orderId}")
    List<OrderItemMP> selectByOrderId(Long orderId);
}
