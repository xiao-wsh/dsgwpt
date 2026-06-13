package com.md.basePlatform.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.md.basePlatform.domain.Product;
import com.md.basePlatform.domain.dto.ProductSaveDTO;
import com.md.basePlatform.repository.ProductRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 商品 CRUD 接口全覆盖测试。
 *
 * <p>测试场景：
 * <ul>
 *   <li><b>查询</b>：分页列表、分类筛选、关键词搜索、空结果、详情、不存在的 ID</li>
 *   <li><b>新增</b>：正常、名称缺失、价格为空、负数库存、空分类、同名冲突</li>
 *   <li><b>更新</b>：正常、不存在、校验失败</li>
 *   <li><b>删除</b>：正常、不存在</li>
 *   <li><b>异常</b>：错误 JSON、参数类型错误</li>
 * </ul>
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ProductRepository productRepository;

    private static Long createdProductId;

    /** 预置测试数据：插入 3 个在售商品。 */
    @BeforeEach
    void setUp() {
        if (productRepository.count() > 0) return;
        Product p1 = new Product();
        p1.setName("机械键盘 RGB"); p1.setPrice(new BigDecimal("299.00"));
        p1.setStock(100); p1.setCategory("电子产品");
        p1.setDescription("测试键盘"); p1.setStatus("ON_SALE"); p1.setDeleted(false);
        productRepository.save(p1);

        Product p2 = new Product();
        p2.setName("无线耳机 Pro"); p2.setPrice(new BigDecimal("459.00"));
        p2.setStock(200); p2.setCategory("电子产品");
        p2.setDescription("测试耳机"); p2.setStatus("ON_SALE"); p2.setDeleted(false);
        productRepository.save(p2);

        Product p3 = new Product();
        p3.setName("办公椅 人体工学"); p3.setPrice(new BigDecimal("1299.00"));
        p3.setStock(50); p3.setCategory("办公家具");
        p3.setDescription("测试椅子"); p3.setStatus("ON_SALE"); p3.setDeleted(false);
        productRepository.save(p3);
    }

    // ==================== 1. Query — 分页列表 ====================

    @Test
    @Order(1)
    void should_list_products_with_default_pagination() throws Exception {
        mockMvc.perform(get("/api/v1/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.content").isArray())
                .andExpect(jsonPath("$.data.content.length()").value(greaterThan(0)))
                .andExpect(jsonPath("$.data.page").value(0))
                .andExpect(jsonPath("$.data.totalElements").value(greaterThan(0)));
    }

    @Test
    @Order(2)
    void should_list_products_with_category_filter() throws Exception {
        mockMvc.perform(get("/api/v1/products")
                        .param("category", "电子产品")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.content.length()").value(greaterThan(0)))
                .andExpect(jsonPath("$.data.content[*].category")
                        .value(everyItem(is("电子产品"))));
    }

    @Test
    @Order(3)
    void should_list_products_with_keyword_search() throws Exception {
        mockMvc.perform(get("/api/v1/products")
                        .param("keyword", "键盘"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.totalElements").value(greaterThan(0)));
    }

    @Test
    @Order(4)
    void should_return_empty_page_for_no_match() throws Exception {
        mockMvc.perform(get("/api/v1/products")
                        .param("keyword", "ZZZZ_NOT_EXIST_XYZ"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.content").isEmpty())
                .andExpect(jsonPath("$.data.totalElements").value(0));
    }

    // ==================== 2. Query — 详情 ====================

    @Test
    @Order(5)
    void should_get_product_detail() throws Exception {
        Long id = productRepository.findAll().get(0).getId();
        mockMvc.perform(get("/api/v1/products/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(id))
                .andExpect(jsonPath("$.data.name").exists())
                .andExpect(jsonPath("$.data.price").exists());
    }

    @Test
    @Order(6)
    void should_return_404_for_nonexistent_product() throws Exception {
        mockMvc.perform(get("/api/v1/products/99999"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(404))
                .andExpect(jsonPath("$.message").value("商品不存在"));
    }

    // ==================== 3. Add — 新增商品 ====================

    @Test
    @Order(7)
    void should_create_product_successfully() throws Exception {
        ProductSaveDTO dto = new ProductSaveDTO();
        dto.setName("API测试商品-" + System.currentTimeMillis());
        dto.setDescription("这是一段测试描述");
        dto.setPrice(new BigDecimal("99.99"));
        dto.setStock(100);
        dto.setCategory("测试分类");

        String json = mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(201))
                .andExpect(jsonPath("$.message").value("创建成功"))
                .andExpect(jsonPath("$.data.id").isNumber())
                .andExpect(jsonPath("$.data.name").value(dto.getName()))
                .andExpect(jsonPath("$.data.status").value("ON_SALE"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        createdProductId = objectMapper.readTree(json).get("data").get("id").asLong();
    }

    @Test
    @Order(8)
    void should_fail_create_with_empty_name() throws Exception {
        ProductSaveDTO dto = new ProductSaveDTO();
        dto.setName("");
        dto.setPrice(new BigDecimal("99.99"));
        dto.setStock(10);
        dto.setCategory("测试");

        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value(containsString("商品名称")));
    }

    @Test
    @Order(9)
    void should_fail_create_with_null_price() throws Exception {
        ProductSaveDTO dto = new ProductSaveDTO();
        dto.setName("测试商品-" + System.currentTimeMillis());
        dto.setPrice(null);
        dto.setStock(10);
        dto.setCategory("测试");

        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value(containsString("商品价格")));
    }

    @Test
    @Order(10)
    void should_fail_create_with_negative_stock() throws Exception {
        ProductSaveDTO dto = new ProductSaveDTO();
        dto.setName("测试商品-" + System.currentTimeMillis());
        dto.setPrice(new BigDecimal("99.99"));
        dto.setStock(-5);
        dto.setCategory("测试");

        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("库存")));
    }

    @Test
    @Order(11)
    void should_fail_create_with_empty_category() throws Exception {
        ProductSaveDTO dto = new ProductSaveDTO();
        dto.setName("测试商品-" + System.currentTimeMillis());
        dto.setPrice(new BigDecimal("99.99"));
        dto.setStock(10);
        dto.setCategory("");

        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("商品分类")));
    }

    @Test
    @Order(12)
    void should_fail_create_with_duplicate_name() throws Exception {
        ProductSaveDTO dto = new ProductSaveDTO();
        dto.setName("机械键盘 RGB");     // 与预置数据同名
        dto.setPrice(new BigDecimal("88.00"));
        dto.setStock(10);
        dto.setCategory("测试");

        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(409))
                .andExpect(jsonPath("$.message").value(containsString("已存在")));
    }

    // ==================== 4. Update — 更新商品 ====================

    @Test
    @Order(13)
    void should_update_product_successfully() throws Exception {
        ProductSaveDTO dto = new ProductSaveDTO();
        dto.setName("已更新商品-" + System.currentTimeMillis());
        dto.setDescription("更新后的描述");
        dto.setPrice(new BigDecimal("199.99"));
        dto.setStock(200);
        dto.setCategory("新分类");

        mockMvc.perform(put("/api/v1/products/" + createdProductId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.name").value(dto.getName()))
                .andExpect(jsonPath("$.data.price").value(199.99))
                .andExpect(jsonPath("$.data.stock").value(200))
                .andExpect(jsonPath("$.data.category").value("新分类"));
    }

    @Test
    @Order(14)
    void should_fail_update_nonexistent() throws Exception {
        ProductSaveDTO dto = new ProductSaveDTO();
        dto.setName("随便");
        dto.setPrice(new BigDecimal("10.00"));
        dto.setStock(1);
        dto.setCategory("测试");

        mockMvc.perform(put("/api/v1/products/99999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(404))
                .andExpect(jsonPath("$.message").value("商品不存在"));
    }

    // ==================== 5. Delete — 软删除 ====================

    @Test
    @Order(15)
    void should_soft_delete_product() throws Exception {
        // 先建一个专门用于删除测试的商品
        ProductSaveDTO dto = new ProductSaveDTO();
        dto.setName("待删除商品-" + System.currentTimeMillis());
        dto.setPrice(new BigDecimal("50.00"));
        dto.setStock(10);
        dto.setCategory("测试");

        String json = mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        Long deleteId = objectMapper.readTree(json).get("data").get("id").asLong();

        // 删除
        mockMvc.perform(delete("/api/v1/products/" + deleteId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        // 删除后列表里不应再出现该商品
        mockMvc.perform(get("/api/v1/products").param("keyword", dto.getName()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(0));
    }

    @Test
    @Order(16)
    void should_fail_delete_nonexistent() throws Exception {
        mockMvc.perform(delete("/api/v1/products/99999"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(404))
                .andExpect(jsonPath("$.message").value("商品不存在"));
    }

    // ==================== 6. 异常场景 ====================

    @Test
    @Order(17)
    void should_return_400_for_invalid_json() throws Exception {
        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("not valid json {{{"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    @Order(18)
    void should_return_400_for_type_mismatch() throws Exception {
        // 路径参数 ID 传入非数字
        mockMvc.perform(get("/api/v1/products/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value(containsString("参数类型错误")));
    }

    @Test
    @Order(19)
    void should_return_result_structure_for_all_errors() throws Exception {
        // 验证所有错误响应都遵循 Result 结构
        mockMvc.perform(get("/api/v1/products/99999"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").isNumber())
                .andExpect(jsonPath("$.message").isString());
    }
}
