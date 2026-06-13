package com.md.basePlatform.controller;

import com.md.basePlatform.common.Result;
import com.md.basePlatform.domain.CartItem;
import com.md.basePlatform.domain.User;
import com.md.basePlatform.service.CartService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 购物车控制器 — 购物车 CRUD。
 */
@RestController
@RequestMapping("/api/v1/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    /**
     * 获取当前用户的购物车列表。
     *
     * @param user 当前登录用户
     * @return 购物车项列表
     */
    @GetMapping
    public Result<List<CartItem>> list(@AuthenticationPrincipal User user) {
        return Result.success(cartService.listByUserId(user.getId()));
    }

    /**
     * 添加商品到购物车。
     *
     * @param user  当前登录用户
     * @param body  请求体（productId, quantity）
     * @return 购物车项
     */
    @PostMapping
    public Result<CartItem> add(@AuthenticationPrincipal User user,
                                @RequestBody Map<String, Object> body) {
        Long productId = Long.valueOf(body.get("productId").toString());
        Integer quantity = body.containsKey("quantity")
                ? Integer.valueOf(body.get("quantity").toString()) : 1;
        CartItem item = cartService.addToCart(user.getId(), productId, quantity);
        return Result.success(item);
    }

    /**
     * 更新购物车项数量。
     *
     * @param id    购物车项 ID
     * @param user  当前登录用户
     * @param body  请求体（quantity）
     * @return 更新后的购物车项
     */
    @PutMapping("/{id}")
    public Result<CartItem> update(@PathVariable("id") Long id,
                                   @AuthenticationPrincipal User user,
                                   @RequestBody Map<String, Object> body) {
        Integer quantity = Integer.valueOf(body.get("quantity").toString());
        CartItem item = cartService.updateQuantity(id, user.getId(), quantity);
        return Result.success(item);
    }

    /**
     * 删除购物车项。
     *
     * @param id   购物车项 ID
     * @param user 当前登录用户
     * @return 空响应
     */
    @DeleteMapping("/{id}")
    public Result<Void> remove(@PathVariable("id") Long id,
                               @AuthenticationPrincipal User user) {
        cartService.removeItem(id, user.getId());
        return Result.success();
    }

    /**
     * 清空当前用户购物车。
     *
     * @param user 当前登录用户
     * @return 空响应
     */
    @DeleteMapping
    public Result<Void> clearAll(@AuthenticationPrincipal User user) {
        cartService.clearCart(user.getId());
        return Result.success();
    }
}
