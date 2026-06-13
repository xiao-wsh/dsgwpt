package com.md.basePlatform.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.md.basePlatform.domain.mp.OrderMP;
import com.md.basePlatform.exception.BusinessException;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class OrderCrudServiceTest {

    @Autowired
    private OrderCrudService orderCrudService;

    private static Long createdOrderId;
    private static String createdOrderNo;

    @Test
    @Order(1)
    void should_create_order_successfully() {
        OrderMP order = new OrderMP();
        order.setUserId(1L);
        order.setTotalAmount(new BigDecimal("299.00"));
        order.setStatus("PENDING");
        order.setReceiverName("张三");
        order.setReceiverPhone("13800138000");
        order.setReceiverAddress("北京市朝阳区");

        OrderMP result = orderCrudService.create(order);

        assertNotNull(result.getId());
        assertNotNull(result.getOrderNo());
        assertEquals("PENDING", result.getStatus());
        assertEquals(new BigDecimal("299.00"), result.getTotalAmount());
        createdOrderId = result.getId();
        createdOrderNo = result.getOrderNo();
    }

    @Test
    @Order(2)
    void should_find_order_by_id() {
        OrderMP result = orderCrudService.findById(createdOrderId);

        assertEquals(createdOrderId, result.getId());
        assertEquals("张三", result.getReceiverName());
    }

    @Test
    @Order(3)
    void should_find_order_by_order_no() {
        OrderMP result = orderCrudService.findByOrderNo(createdOrderNo);

        assertEquals(createdOrderNo, result.getOrderNo());
        assertEquals("13800138000", result.getReceiverPhone());
    }

    @Test
    @Order(4)
    void should_throw_exception_when_find_by_invalid_id() {
        assertThrows(BusinessException.class, () -> orderCrudService.findById(99999L));
    }

    @Test
    @Order(5)
    void should_list_page_without_user_filter() {
        Page<OrderMP> page = new Page<>(1, 10);
        IPage<OrderMP> result = orderCrudService.listPage(page, null);

        assertTrue(result.getTotal() >= 1);
        assertFalse(result.getRecords().isEmpty());
    }

    @Test
    @Order(6)
    void should_list_page_with_user_filter() {
        Page<OrderMP> page = new Page<>(1, 10);
        IPage<OrderMP> result = orderCrudService.listPage(page, 1L);

        assertTrue(result.getTotal() >= 1);
    }

    @Test
    @Order(7)
    void should_update_order_status() {
        OrderMP result = orderCrudService.updateStatus(createdOrderId, "PAID");

        assertEquals("PAID", result.getStatus());
    }

    @Test
    @Order(8)
    void should_soft_delete_order() {
        boolean result = orderCrudService.delete(createdOrderId);
        assertTrue(result);

        // 软删除后查询应抛出异常
        assertThrows(BusinessException.class, () -> orderCrudService.findById(createdOrderId));
    }

    @Test
    @Order(9)
    void should_list_page_exclude_deleted() {
        Page<OrderMP> page = new Page<>(1, 10);
        IPage<OrderMP> result = orderCrudService.listPage(page, null);

        // 软删除的订单不应出现在列表中
        boolean hasDeleted = result.getRecords().stream()
                .anyMatch(o -> o.getId().equals(createdOrderId));
        assertFalse(hasDeleted);
    }
}
