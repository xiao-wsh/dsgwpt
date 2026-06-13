package com.md.basePlatform.service.impl;

import com.md.basePlatform.domain.CartItem;
import com.md.basePlatform.domain.Product;
import com.md.basePlatform.exception.BusinessException;
import com.md.basePlatform.repository.CartItemRepository;
import com.md.basePlatform.service.CartService;
import com.md.basePlatform.service.ProductService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * 购物车服务实现。
 */
@Service
public class CartServiceImpl implements CartService {

    private final CartItemRepository cartItemRepository;
    private final ProductService productService;

    public CartServiceImpl(CartItemRepository cartItemRepository,
                           ProductService productService) {
        this.cartItemRepository = cartItemRepository;
        this.productService = productService;
    }

    /**
     * 查询用户购物车列表。
     *
     * @param userId 用户 ID
     * @return 购物车项列表
     */
    @Override
    public List<CartItem> listByUserId(Long userId) {
        return cartItemRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    /**
     * 添加商品到购物车（已存在则累加数量）。
     *
     * @param userId    用户 ID
     * @param productId 商品 ID
     * @param quantity  数量
     * @return 购物车项
     */
    @Override
    @Transactional
    public CartItem addToCart(Long userId, Long productId, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new BusinessException("数量必须大于 0");
        }

        Product product = productService.findOnSaleById(productId);

        if (product.getStock() < quantity) {
            throw new BusinessException("库存不足");
        }

        Optional<CartItem> existing = cartItemRepository.findByUserIdAndProductId(userId, productId);
        if (existing.isPresent()) {
            CartItem item = existing.get();
            int newQuantity = item.getQuantity() + quantity;
            if (product.getStock() < newQuantity) {
                throw new BusinessException("库存不足");
            }
            item.setQuantity(newQuantity);
            return cartItemRepository.save(item);
        }

        CartItem item = new CartItem(userId, product, quantity);
        return cartItemRepository.save(item);
    }

    /**
     * 更新购物车项数量。
     *
     * @param cartItemId 购物车项 ID
     * @param userId     用户 ID
     * @param quantity   新数量
     * @return 更新后的购物车项
     */
    @Override
    @Transactional
    public CartItem updateQuantity(Long cartItemId, Long userId, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new BusinessException("数量必须大于 0");
        }

        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new BusinessException("购物车项不存在"));

        if (!item.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权操作");
        }

        if (item.getProduct().getStock() < quantity) {
            throw new BusinessException("库存不足");
        }

        item.setQuantity(quantity);
        return cartItemRepository.save(item);
    }

    /**
     * 删除购物车项。
     *
     * @param cartItemId 购物车项 ID
     * @param userId     用户 ID
     */
    @Override
    @Transactional
    public void removeItem(Long cartItemId, Long userId) {
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new BusinessException("购物车项不存在"));

        if (!item.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权操作");
        }

        cartItemRepository.delete(item);
    }

    /**
     * 清空用户购物车。
     *
     * @param userId 用户 ID
     */
    @Override
    @Transactional
    public void clearCart(Long userId) {
        cartItemRepository.deleteByUserId(userId);
    }
}
