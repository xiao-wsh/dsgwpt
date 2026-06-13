package com.md.basePlatform.repository;

import com.md.basePlatform.domain.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 订单数据访问接口。
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * 按用户 ID 分页查询订单（倒序）。
     *
     * @param userId   用户 ID
     * @param pageable 分页参数
     * @return 订单分页
     */
    Page<Order> findByUserIdAndDeletedFalseOrderByCreatedAtDesc(Long userId, Pageable pageable);

    /**
     * 根据订单号查找订单。
     *
     * @param orderNo 订单号
     * @return Optional Order
     */
    Optional<Order> findByOrderNo(String orderNo);

    /**
     * 查询用户单条订单详情。
     *
     * @param id     订单 ID
     * @param userId 用户 ID
     * @return Optional Order
     */
    Optional<Order> findByIdAndUserIdAndDeletedFalse(Long id, Long userId);
}
