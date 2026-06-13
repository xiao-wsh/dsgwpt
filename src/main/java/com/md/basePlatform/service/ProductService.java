package com.md.basePlatform.service;

import com.md.basePlatform.domain.Product;
import com.md.basePlatform.domain.dto.ProductSaveDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * 商品服务接口 — 查询 + 增删改。
 */
public interface ProductService {

    // ==================== 查询 ====================

    Page<Product> search(String keyword, String category, Pageable pageable);

    Product findById(Long id);

    Product findOnSaleById(Long id);

    // ==================== 增删改 ====================

    Product create(ProductSaveDTO dto);

    Product update(Long id, ProductSaveDTO dto);

    void delete(Long id);

    // ==================== 库存 ====================

    void decreaseStock(Long id, int quantity);
}
