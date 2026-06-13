package com.md.basePlatform.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.md.basePlatform.domain.mp.OrderMP;

/**
 * 订单 CRUD 服务接口（MyBatis Plus）。
 */
public interface OrderCrudService {

    /**
     * 分页查询订单。
     *
     * @param page   分页参数
     * @param userId 用户 ID（可选，null 查全部）
     * @return 分页结果
     */
    IPage<OrderMP> listPage(Page<OrderMP> page, Long userId);

    /**
     * 根据 ID 查询订单。
     *
     * @param id 订单 ID
     * @return 订单实体
     */
    OrderMP findById(Long id);

    /**
     * 根据订单号查询。
     *
     * @param orderNo 订单号
     * @return 订单实体
     */
    OrderMP findByOrderNo(String orderNo);

    /**
     * 创建订单。
     *
     * @param order 订单实体
     * @return 创建后的订单（含自增 ID）
     */
    OrderMP create(OrderMP order);

    /**
     * 更新订单状态。
     *
     * @param id     订单 ID
     * @param status 新状态
     * @return 更新后的订单
     */
    OrderMP updateStatus(Long id, String status);

    /**
     * 软删除订单。
     *
     * @param id 订单 ID
     * @return true 表示成功
     */
    boolean delete(Long id);
}
