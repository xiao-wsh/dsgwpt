package com.md.basePlatform.service;

import com.md.basePlatform.domain.Product;
import com.md.basePlatform.exception.BusinessException;
import com.md.basePlatform.repository.ProductRepository;
import com.md.basePlatform.service.impl.ProductServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductServiceImpl productService;

    @Test
    void should_return_product_page_when_search_by_keyword() {
        Product product = new Product();
        product.setId(1L);
        product.setName("机械键盘");
        product.setPrice(new BigDecimal("299.00"));
        Page<Product> page = new PageImpl<>(List.of(product));

        when(productRepository.findByCategoryAndKeyword(null, "键盘", PageRequest.of(0, 12)))
                .thenReturn(page);

        Page<Product> result = productService.search("键盘", null, PageRequest.of(0, 12));

        assertEquals(1, result.getTotalElements());
    }

    @Test
    void should_return_product_when_find_by_valid_id() {
        Product product = new Product();
        product.setId(1L);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        Product result = productService.findById(1L);
        assertEquals(1L, result.getId());
    }

    @Test
    void should_throw_exception_when_find_by_nonexistent_id() {
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(BusinessException.class, () -> productService.findById(999L));
    }

    @Test
    void should_decrease_stock_successfully_when_stock_sufficient() {
        Product product = new Product();
        product.setId(1L);
        product.setStock(10);
        product.setStatus("ON_SALE");
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        productService.decreaseStock(1L, 3);

        assertEquals(7, product.getStock());
        verify(productRepository).save(product);
    }

    @Test
    void should_throw_exception_when_decrease_stock_insufficient() {
        Product product = new Product();
        product.setId(1L);
        product.setName("测试商品");
        product.setStock(2);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        assertThrows(BusinessException.class, () -> productService.decreaseStock(1L, 5));
        verify(productRepository, never()).save(any());
    }
}
