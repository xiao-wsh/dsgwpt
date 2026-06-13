package com.md.basePlatform.service;

import com.md.basePlatform.domain.User;
import com.md.basePlatform.domain.dto.LoginRequest;

/**
 * 用户服务接口。
 */
public interface UserService {

    /**
     * 用户登录，返回 JWT Token。
     *
     * @param request 登录请求
     * @return JWT Token
     */
    String login(LoginRequest request);

    /**
     * 根据用户名查找用户。
     *
     * @param username 用户名
     * @return 用户实体
     */
    User findByUsername(String username);

    /**
     * 根据 ID 查找用户。
     *
     * @param id 用户 ID
     * @return 用户实体
     */
    User findById(Long id);
}
