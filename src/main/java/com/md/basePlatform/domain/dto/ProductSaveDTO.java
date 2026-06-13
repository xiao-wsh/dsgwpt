package com.md.basePlatform.domain.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

/**
 * 商品新增 / 更新请求 DTO。
 * <p>使用 Jakarta Validation 注解进行参数校验。
 */
public class ProductSaveDTO {

    @NotBlank(message = "商品名称不能为空")
    @Size(max = 200, message = "商品名称最长 200 个字符")
    private String name;

    @Size(max = 2000, message = "商品描述最长 2000 个字符")
    private String description;

    @NotNull(message = "商品价格不能为空")
    @DecimalMin(value = "0.01", message = "商品价格必须大于 0")
    @Digits(integer = 8, fraction = 2, message = "价格整数部分最长 8 位，小数 2 位")
    private BigDecimal price;

    @NotNull(message = "商品库存不能为空")
    @Min(value = 0, message = "库存不能为负数")
    @Max(value = 999999, message = "库存超出上限")
    private Integer stock;

    @NotBlank(message = "商品分类不能为空")
    @Size(max = 50, message = "分类名称最长 50 个字符")
    private String category;

    @Size(max = 500, message = "图片 URL 最长 500 个字符")
    private String imageUrl;

    // ==================== Getters / Setters ====================

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}
