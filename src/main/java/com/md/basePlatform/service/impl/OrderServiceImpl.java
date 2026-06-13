package com.md.basePlatform.service.impl;

import com.md.basePlatform.domain.CartItem;
import com.md.basePlatform.domain.Order;
import com.md.basePlatform.domain.OrderItem;
import com.md.basePlatform.domain.Product;
import com.md.basePlatform.domain.dto.OrderRequest;
import com.md.basePlatform.exception.BusinessException;
import com.md.basePlatform.repository.CartItemRepository;
import com.md.basePlatform.repository.OrderRepository;
import com.md.basePlatform.service.OrderService;
import com.md.basePlatform.service.ProductService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * 订单服务实现。
 */
@Service
public class OrderServiceImpl implements OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderServiceImpl.class);

    private final OrderRepository orderRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductService productService;

    public OrderServiceImpl(OrderRepository orderRepository,
                            CartItemRepository cartItemRepository,
                            ProductService productService) {
        this.orderRepository = orderRepository;
        this.cartItemRepository = cartItemRepository;
        this.productService = productService;
    }

    /**
     * 从购物车结算创建订单。
     *
     * @param userId  用户 ID
     * @param request 下单请求（含收货信息）
     * @return 创建的订单
     */
    @Override
    @Transactional
    public Order createFromCart(Long userId, OrderRequest request) {
        List<CartItem> cartItems = cartItemRepository.findByUserIdOrderByCreatedAtDesc(userId);
        if (cartItems.isEmpty()) {
            throw new BusinessException("购物车为空，无法下单");
        }

        Order order = buildOrder(userId, request, cartItems.stream()
                .map(ci -> new OrderItemRequestWrapper(ci.getProduct().getId(), ci.getQuantity()))
                .toList());

        // 清空购物车
        cartItemRepository.deleteByUserId(userId);

        log.info("用户 {} 从购物车创建订单: {}", userId, order.getOrderNo());
        return order;
    }

    /**
     * 直接购买单件商品。
     *
     * @param userId    用户 ID
     * @param productId 商品 ID
     * @param quantity  数量
     * @param request   下单请求
     * @return 创建的订单
     */
    @Override
    @Transactional
    public Order createDirect(Long userId, Long productId, Integer quantity,
                              OrderRequest request) {
        Order order = buildOrder(userId, request,
                List.of(new OrderItemRequestWrapper(productId, quantity)));

        log.info("用户 {} 直接购买创建订单: {}", userId, order.getOrderNo());
        return order;
    }

    /**
     * 分页查询用户订单。
     *
     * @param userId   用户 ID
     * @param pageable 分页参数
     * @return 订单分页
     */
    @Override
    public Page<Order> listByUserId(Long userId, Pageable pageable) {
        return orderRepository.findByUserIdAndDeletedFalseOrderByCreatedAtDesc(userId, pageable);
    }

    /**
     * 查询订单详情。
     *
     * @param id     订单 ID
     * @param userId 用户 ID
     * @return 订单实体
     */
    @Override
    public Order findByIdAndUserId(Long id, Long userId) {
        return orderRepository.findByIdAndUserIdAndDeletedFalse(id, userId)
                .orElseThrow(() -> new BusinessException(404, "订单不存在"));
    }

    /**
     * 构建订单（扣库存、创建订单与订单项）。
     */
    private Order buildOrder(Long userId, OrderRequest request,
                             List<OrderItemRequestWrapper> wrappers) {
        Order order = new Order();
        order.setUserId(userId);
        order.setReceiverName(request.getReceiverName());
        order.setReceiverPhone(request.getReceiverPhone());
        order.setReceiverAddress(request.getReceiverAddress());
        order.setTotalAmount(BigDecimal.ZERO);

        order = orderRepository.save(order);

        BigDecimal total = BigDecimal.ZERO;
        for (OrderItemRequestWrapper wrapper : wrappers) {
            Product product = productService.findOnSaleById(wrapper.productId);
            productService.decreaseStock(product.getId(), wrapper.quantity);

            OrderItem item = new OrderItem(
                    order,
                    product.getId(),
                    product.getName(),
                    product.getPrice(),
                    wrapper.quantity
            );
            order.getItems().add(item);
            total = total.add(item.getSubtotal());
        }

        order.setTotalAmount(total);
        return orderRepository.save(order);
    }

    /**
     * 内部包装类 — 避免与 DTO 内嵌类混淆。
     */
    private record OrderItemRequestWrapper(Long productId, Integer quantity) {}
}
