package com.md.basePlatform.repository;

import com.md.basePlatform.domain.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * 订单项数据访问接口。
 */
@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
}
