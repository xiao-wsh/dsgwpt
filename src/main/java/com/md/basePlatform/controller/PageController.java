package com.md.basePlatform.controller;

import com.md.basePlatform.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 页面控制器 — Thymeleaf 服务端渲染路由。
 */
@Controller
public class PageController {

    private final ProductService productService;

    public PageController(ProductService productService) {
        this.productService = productService;
    }

    /**
     * 首页 — 商品由前端异步加载。
     */
    @GetMapping("/")
    public String index() {
        return "index";
    }

    /**
     * 商品详情页。父组件向子组件（促销标签、倒计时）传值。
     */
    @GetMapping("/products/{id}")
    public String productDetail(@PathVariable("id") Long id, Model model) {
        model.addAttribute("product", productService.findById(id));

        // 父组件生成促销数据，传给子组件
        int mod = (int) (id % 4);
        String promoType;
        String promoLabel;
        String discount;
        int endHours;

        switch (mod) {
            case 0:
                promoType = "秒杀"; discount = "5折"; promoLabel = "限时秒杀 5折"; endHours = 1; break;
            case 1:
                promoType = "限时特价"; discount = "8折"; promoLabel = "限时特价 8折"; endHours = 3; break;
            case 2:
                promoType = "满减"; discount = "满200减30"; promoLabel = "满200减30"; endHours = 6; break;
            default:
                promoType = "新人"; discount = "首单9折"; promoLabel = "新人首单9折"; endHours = 24; break;
        }

        model.addAttribute("promoType", promoType);
        model.addAttribute("promoDiscount", discount);
        model.addAttribute("promoLabel", promoLabel);
        model.addAttribute("promoEndTime",
                java.time.LocalDateTime.now().plusHours(endHours).toString());

        return "product-detail";
    }

    /**
     * 购物车页面。
     */
    @GetMapping("/cart")
    public String cart() {
        return "cart";
    }

    /**
     * 订单列表页面。
     */
    @GetMapping("/orders")
    public String orders() {
        return "orders";
    }

    /**
     * 下单成功页面。
     */
    @GetMapping("/order-success")
    public String orderSuccess(@RequestParam("orderNo") String orderNo, Model model) {
        model.addAttribute("orderNo", orderNo);
        return "order-success";
    }

    /**
     * 登录页面。
     */
    @GetMapping("/login")
    public String login() {
        return "login";
    }
}
