package com.md.basePlatform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.md.basePlatform.domain.mp.OrderMP;
import com.md.basePlatform.exception.BusinessException;
import com.md.basePlatform.mapper.OrderMapper;
import com.md.basePlatform.service.OrderCrudService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * 订单 CRUD 服务实现（MyBatis Plus）。
 */
@Service
public class OrderCrudServiceImpl implements OrderCrudService {

    private final OrderMapper orderMapper;

    public OrderCrudServiceImpl(OrderMapper orderMapper) {
        this.orderMapper = orderMapper;
    }

    /**
     * 分页查询订单。
     */
    @Override
    public IPage<OrderMP> listPage(Page<OrderMP> page, Long userId) {
        return orderMapper.selectPageByUserId(page, userId);
    }

    /**
     * 根据 ID 查询订单。
     */
    @Override
    public OrderMP findById(Long id) {
        LambdaQueryWrapper<OrderMP> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderMP::getId, id);
        OrderMP order = orderMapper.selectOne(wrapper);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        return order;
    }

    /**
     * 根据订单号查询。
     */
    @Override
    public OrderMP findByOrderNo(String orderNo) {
        LambdaQueryWrapper<OrderMP> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderMP::getOrderNo, orderNo);
        OrderMP order = orderMapper.selectOne(wrapper);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        return order;
    }

    /**
     * 创建订单。
     */
    @Override
    @Transactional
    public OrderMP create(OrderMP order) {
        if (order.getOrderNo() == null || order.getOrderNo().isBlank()) {
            order.setOrderNo(UUID.randomUUID().toString().replace("-", "").substring(0, 20));
        }
        if (order.getStatus() == null) {
            order.setStatus("PENDING");
        }
        orderMapper.insert(order);
        return order;
    }

    /**
     * 更新订单状态。
     */
    @Override
    @Transactional
    public OrderMP updateStatus(Long id, String status) {
        OrderMP order = findById(id);
        order.setStatus(status);
        orderMapper.updateById(order);
        return order;
    }

    /**
     * 软删除订单。
     */
    @Override
    @Transactional
    public boolean delete(Long id) {
        findById(id);
        return orderMapper.deleteById(id) > 0;
    }
}
