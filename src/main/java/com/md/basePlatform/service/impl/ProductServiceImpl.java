package com.md.basePlatform.service.impl;

import com.md.basePlatform.domain.Product;
import com.md.basePlatform.domain.dto.ProductSaveDTO;
import com.md.basePlatform.exception.BusinessException;
import com.md.basePlatform.repository.ProductRepository;
import com.md.basePlatform.service.ProductService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 商品服务实现 — JPA + 业务校验。
 */
@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    public ProductServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // ==================== 查询 ====================

    @Override
    public Page<Product> search(String keyword, String category, Pageable pageable) {
        String kw = (keyword == null || keyword.isBlank()) ? null : keyword.trim();
        String cat = (category == null || category.isBlank()) ? null : category.trim();
        return productRepository.findByCategoryAndKeyword(cat, kw, pageable);
    }

    @Override
    public Product findById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "商品不存在"));
    }

    @Override
    public Product findOnSaleById(Long id) {
        Product product = findById(id);
        if (!"ON_SALE".equals(product.getStatus())) {
            throw new BusinessException("商品已下架或缺货");
        }
        return product;
    }

    // ==================== 增删改 ====================

    @Override
    @Transactional
    public Product create(ProductSaveDTO dto) {
        if (productRepository.existsByNameAndDeletedFalse(dto.getName())) {
            throw new BusinessException(409, "商品名称「" + dto.getName() + "」已存在");
        }
        Product product = new Product();
        applyDTO(product, dto);
        product.setStatus("ON_SALE");
        product.setDeleted(false);
        return productRepository.save(product);
    }

    @Override
    @Transactional
    public Product update(Long id, ProductSaveDTO dto) {
        Product product = findById(id);
        if (!product.getName().equals(dto.getName())
                && productRepository.existsByNameAndDeletedFalse(dto.getName())) {
            throw new BusinessException(409, "商品名称「" + dto.getName() + "」已存在");
        }
        applyDTO(product, dto);
        return productRepository.save(product);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Product product = findById(id);
        product.setDeleted(true);
        productRepository.save(product);
    }

    // ==================== 库存 ====================

    @Override
    @Transactional
    public void decreaseStock(Long id, int quantity) {
        Product product = findById(id);
        if (product.getStock() < quantity) {
            throw new BusinessException("商品「" + product.getName() + "」库存不足，当前库存: "
                    + product.getStock());
        }
        product.setStock(product.getStock() - quantity);
        if (product.getStock() == 0) {
            product.setStatus("OUT_OF_STOCK");
        }
        productRepository.save(product);
    }

    // ==================== 私有方法 ====================

    private void applyDTO(Product product, ProductSaveDTO dto) {
        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setStock(dto.getStock());
        product.setCategory(dto.getCategory());
        product.setImageUrl(dto.getImageUrl());
    }
}
