package com.md.basePlatform.common;

import java.util.List;

/**
 * 分页查询统一响应。
 * <pre>{@code
 *   {
 *     "content": [...],
 *     "page": 0,
 *     "size": 10,
 *     "totalElements": 100,
 *     "totalPages": 10
 *   }
 * }</pre>
 *
 * @param <T> 列表元素类型
 */
public class PageResult<T> {

    private List<T> content;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;

    /**
     * 构造分页结果。
     *
     * @param content       当前页数据
     * @param page          当前页码（0-based）
     * @param size          每页大小
     * @param totalElements 总记录数
     * @param totalPages    总页数
     */
    public PageResult(List<T> content, int page, int size, long totalElements, int totalPages) {
        this.content = content;
        this.page = page;
        this.size = size;
        this.totalElements = totalElements;
        this.totalPages = totalPages;
    }

    /** 从 Spring Data Page 对象快捷构造。 */
    public static <T> PageResult<T> of(org.springframework.data.domain.Page<T> springPage) {
        return new PageResult<>(
                springPage.getContent(),
                springPage.getNumber(),
                springPage.getSize(),
                springPage.getTotalElements(),
                springPage.getTotalPages()
        );
    }

    /** 空分页结果。 */
    public static <T> PageResult<T> empty(int page, int size) {
        return new PageResult<>(List.of(), page, size, 0, 0);
    }

    // ==================== Getters ====================

    public List<T> getContent() { return content; }
    public int getPage() { return page; }
    public int getSize() { return size; }
    public long getTotalElements() { return totalElements; }
    public int getTotalPages() { return totalPages; }
}
