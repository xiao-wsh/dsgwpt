package com.md.basePlatform.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.md.basePlatform.common.Result;
import com.md.basePlatform.domain.mp.OrderMP;
import com.md.basePlatform.service.OrderCrudService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 订单 CRUD 控制器（MyBatis Plus）。
 */
@RestController
@RequestMapping("/api/v1/admin/orders")
public class OrderCrudController {

    private final OrderCrudService orderCrudService;

    public OrderCrudController(OrderCrudService orderCrudService) {
        this.orderCrudService = orderCrudService;
    }

    /**
     * 分页查询订单。
     */
    @GetMapping
    public Result<IPage<OrderMP>> list(
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name = "userId", required = false) Long userId) {
        Page<OrderMP> pageParam = new Page<>(page, size);
        IPage<OrderMP> result = orderCrudService.listPage(pageParam, userId);
        return Result.success(result);
    }

    /**
     * 按 ID 查询订单详情。
     */
    @GetMapping("/{id}")
    public Result<OrderMP> getById(@PathVariable("id") Long id) {
        return Result.success(orderCrudService.findById(id));
    }

    /**
     * 按订单号查询。
     */
    @GetMapping("/no/{orderNo}")
    public Result<OrderMP> getByOrderNo(@PathVariable("orderNo") String orderNo) {
        return Result.success(orderCrudService.findByOrderNo(orderNo));
    }

    /**
     * 创建订单。
     */
    @PostMapping
    public Result<OrderMP> create(@RequestBody OrderMP order) {
        return Result.success(orderCrudService.create(order));
    }

    /**
     * 更新订单状态。
     */
    @PutMapping("/{id}/status")
    public Result<OrderMP> updateStatus(@PathVariable("id") Long id,
                                        @RequestBody Map<String, String> body) {
        return Result.success(orderCrudService.updateStatus(id, body.get("status")));
    }

    /**
     * 软删除订单。
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable("id") Long id) {
        orderCrudService.delete(id);
        return Result.success("删除成功");
    }
}
