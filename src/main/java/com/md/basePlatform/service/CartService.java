package com.md.basePlatform.service;

import com.md.basePlatform.domain.CartItem;

import java.util.List;

/**
 * 购物车服务接口。
 */
public interface CartService {

    /**
     * 查询用户购物车列表。
     *
     * @param userId 用户 ID
     * @return 购物车项列表
     */
    List<CartItem> listByUserId(Long userId);

    /**
     * 添加商品到购物车（已存在则累加数量）。
     *
     * @param userId    用户 ID
     * @param productId 商品 ID
     * @param quantity  数量
     * @return 购物车项
     */
    CartItem addToCart(Long userId, Long productId, Integer quantity);

    /**
     * 更新购物车项数量。
     *
     * @param cartItemId 购物车项 ID
     * @param userId     用户 ID
     * @param quantity   新数量
     * @return 更新后的购物车项
     */
    CartItem updateQuantity(Long cartItemId, Long userId, Integer quantity);

    /**
     * 删除购物车项。
     *
     * @param cartItemId 购物车项 ID
     * @param userId     用户 ID
     */
    void removeItem(Long cartItemId, Long userId);

    /**
     * 清空用户购物车。
     *
     * @param userId 用户 ID
     */
    void clearCart(Long userId);
}
