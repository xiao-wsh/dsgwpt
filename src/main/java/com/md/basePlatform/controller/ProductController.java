package com.md.basePlatform.controller;

import com.md.basePlatform.common.PageResult;
import com.md.basePlatform.common.Result;
import com.md.basePlatform.domain.Product;
import com.md.basePlatform.domain.dto.ProductSaveDTO;
import com.md.basePlatform.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

/**
 * 商品控制器 — RESTful CRUD。
 *
 * <pre>
 *   GET    /api/v1/products          — 分页列表（query）
 *   GET    /api/v1/products/{id}     — 详情（query）
 *   POST   /api/v1/products          — 新增（add）
 *   PUT    /api/v1/products/{id}     — 更新（update）
 *   DELETE /api/v1/products/{id}     — 删除（delete）
 * </pre>
 */
@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // ==================== Query ====================

    /**
     * 商品列表（分页 + 搜索 + 分类筛选）。
     */
    @GetMapping
    public Result<PageResult<Product>> list(
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "category", required = false) String category,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "12") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Product> productPage = productService.search(keyword, category, pageable);
        return Result.page(PageResult.of(productPage));
    }

    /**
     * 商品详情。
     */
    @GetMapping("/{id}")
    public Result<Product> detail(@PathVariable("id") Long id) {
        return Result.success(productService.findById(id));
    }

    // ==================== Add ====================

    /**
     * 新增商品。
     */
    @PostMapping
    public Result<Product> add(@Valid @RequestBody ProductSaveDTO dto) {
        return Result.created(productService.create(dto));
    }

    // ==================== Update ====================

    /**
     * 更新商品。
     */
    @PutMapping("/{id}")
    public Result<Product> update(@PathVariable("id") Long id,
                                  @Valid @RequestBody ProductSaveDTO dto) {
        return Result.success(productService.update(id, dto));
    }

    // ==================== Delete ====================

    /**
     * 删除商品（软删除）。
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable("id") Long id) {
        productService.delete(id);
        return Result.success();
    }
}
