package com.md.basePlatform.service.impl;

import com.md.basePlatform.config.JwtUtil;
import com.md.basePlatform.domain.User;
import com.md.basePlatform.domain.dto.LoginRequest;
import com.md.basePlatform.exception.BusinessException;
import com.md.basePlatform.repository.UserRepository;
import com.md.basePlatform.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * 用户服务实现。
 */
@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public UserServiceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    /**
     * 用户登录。
     *
     * @param request 登录请求
     * @return JWT Token
     */
    @Override
    public String login(LoginRequest request) {
        User user = userRepository.findByUsernameAndDeletedFalse(request.getUsername())
                .orElseThrow(() -> new BusinessException("用户名或密码错误"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }

        return jwtUtil.generateToken(user.getUsername());
    }

    /**
     * 根据用户名查找用户。
     *
     * @param username 用户名
     * @return 用户实体
     */
    @Override
    public User findByUsername(String username) {
        return userRepository.findByUsernameAndDeletedFalse(username)
                .orElseThrow(() -> new BusinessException("用户不存在"));
    }

    /**
     * 根据 ID 查找用户。
     *
     * @param id 用户 ID
     * @return 用户实体
     */
    @Override
    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new BusinessException("用户不存在"));
    }
}
