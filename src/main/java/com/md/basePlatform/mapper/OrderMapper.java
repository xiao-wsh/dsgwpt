package com.md.basePlatform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.md.basePlatform.domain.mp.OrderMP;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 订单 Mapper（MyBatis Plus）。
 */
@Mapper
public interface OrderMapper extends BaseMapper<OrderMP> {

    /**
     * 分页查询订单（按创建时间倒序）。
     *
     * @param page   分页对象
     * @param userId 用户 ID（可选）
     * @return 分页结果
     */
    @Select("SELECT * FROM t_order WHERE deleted = 0 "
            + "AND (#{userId} IS NULL OR user_id = #{userId}) "
            + "ORDER BY created_at DESC")
    IPage<OrderMP> selectPageByUserId(Page<OrderMP> page, @Param("userId") Long userId);
}
