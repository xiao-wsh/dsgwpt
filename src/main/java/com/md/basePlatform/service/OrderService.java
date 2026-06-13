package com.md.basePlatform.service;

import com.md.basePlatform.domain.Order;
import com.md.basePlatform.domain.dto.OrderRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * 订单服务接口。
 */
public interface OrderService {

    /**
     * 创建订单（从购物车结算）。
     *
     * @param userId  用户 ID
     * @param request 下单请求
     * @return 创建的订单
     */
    Order createFromCart(Long userId, OrderRequest request);

    /**
     * 直接购买单件商品。
     *
     * @param userId    用户 ID
     * @param productId 商品 ID
     * @param quantity  数量
     * @param request   下单请求（含收货信息）
     * @return 创建的订单
     */
    Order createDirect(Long userId, Long productId, Integer quantity, OrderRequest request);

    /**
     * 分页查询用户订单。
     *
     * @param userId   用户 ID
     * @param pageable 分页参数
     * @return 订单分页
     */
    Page<Order> listByUserId(Long userId, Pageable pageable);

    /**
     * 查询订单详情。
     *
     * @param id     订单 ID
     * @param userId 用户 ID
     * @return 订单实体
     */
    Order findByIdAndUserId(Long id, Long userId);
}
