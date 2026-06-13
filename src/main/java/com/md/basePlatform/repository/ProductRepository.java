package com.md.basePlatform.repository;

import com.md.basePlatform.domain.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * 商品数据访问接口。
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    /**
     * 按关键字搜索在售商品（匹配名称或描述）。
     */
    @Query("SELECT p FROM Product p WHERE p.deleted = false AND p.status = 'ON_SALE' "
            + "AND (:keyword IS NULL OR p.name LIKE %:keyword% OR p.description LIKE %:keyword%)")
    Page<Product> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);

    /**
     * 按分类筛选在售商品。
     */
    @Query("SELECT p FROM Product p WHERE p.deleted = false AND p.status = 'ON_SALE' "
            + "AND (:category IS NULL OR p.category = :category) "
            + "AND (:keyword IS NULL OR p.name LIKE %:keyword% OR p.description LIKE %:keyword%)")
    Page<Product> findByCategoryAndKeyword(@Param("category") String category,
                                           @Param("keyword") String keyword,
                                           Pageable pageable);

    /**
     * 检查同名未删除商品是否存在（用于新增/更新时的唯一性校验）。
     */
    boolean existsByNameAndDeletedFalse(String name);
}
