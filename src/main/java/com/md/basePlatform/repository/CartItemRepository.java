package com.md.basePlatform.repository;

import com.md.basePlatform.domain.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 购物车数据访问接口。
 */
@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    /**
     * 查询用户的所有购物车项。
     *
     * @param userId 用户 ID
     * @return 购物车项列表
     */
    List<CartItem> findByUserIdOrderByCreatedAtDesc(Long userId);

    /**
     * 查找用户购物车中某商品的项。
     *
     * @param userId    用户 ID
     * @param productId 商品 ID
     * @return Optional CartItem
     */
    Optional<CartItem> findByUserIdAndProductId(Long userId, Long productId);

    /**
     * 清空用户的购物车。
     *
     * @param userId 用户 ID
     */
    void deleteByUserId(Long userId);
}
