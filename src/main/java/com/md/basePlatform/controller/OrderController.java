package com.md.basePlatform.controller;

import com.md.basePlatform.common.PageResult;
import com.md.basePlatform.common.Result;
import com.md.basePlatform.domain.Order;
import com.md.basePlatform.domain.User;
import com.md.basePlatform.domain.dto.OrderRequest;
import com.md.basePlatform.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * 订单控制器 — 下单与订单查询。
 */
@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /**
     * 创建订单（从购物车结算）。
     *
     * @param user    当前登录用户
     * @param request 下单请求
     * @return 创建的订单
     */
    @PostMapping
    public Result<Order> create(@AuthenticationPrincipal User user,
                                @Valid @RequestBody OrderRequest request) {
        Order order = orderService.createFromCart(user.getId(), request);
        return Result.success(order);
    }

    /**
     * 直接购买（不经过购物车）。
     *
     * @param productId 商品 ID
     * @param quantity  数量
     * @param user      当前登录用户
     * @param request   下单请求
     * @return 创建的订单
     */
    @PostMapping("/direct/{productId}")
    public Result<Order> createDirect(@PathVariable("productId") Long productId,
                                      @RequestParam(name = "quantity", defaultValue = "1") Integer quantity,
                                      @AuthenticationPrincipal User user,
                                      @Valid @RequestBody OrderRequest request) {
        Order order = orderService.createDirect(user.getId(), productId, quantity, request);
        return Result.success(order);
    }

    /**
     * 查询当前用户的订单列表。
     *
     * @param user 当前登录用户
     * @param page 页码
     * @param size 每页数量
     * @return 分页订单
     */
    @GetMapping
    public Result<PageResult<Order>> list(@AuthenticationPrincipal User user,
                                          @RequestParam(name = "page", defaultValue = "0") int page,
                                          @RequestParam(name = "size", defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Order> orderPage = orderService.listByUserId(user.getId(), pageable);
        PageResult<Order> pageResult = new PageResult<>(
                orderPage.getContent(),
                orderPage.getNumber(),
                orderPage.getSize(),
                orderPage.getTotalElements(),
                orderPage.getTotalPages()
        );
        return Result.success(pageResult);
    }

    /**
     * 订单详情。
     *
     * @param id   订单 ID
     * @param user 当前登录用户
     * @return 订单详情
     */
    @GetMapping("/{id}")
    public Result<Order> detail(@PathVariable("id") Long id,
                                @AuthenticationPrincipal User user) {
        Order order = orderService.findByIdAndUserId(id, user.getId());
        return Result.success(order);
    }
}
