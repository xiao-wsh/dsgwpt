package com.md.basePlatform.repository;

import com.md.basePlatform.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 用户数据访问接口。
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * 根据用户名查找未删除的用户。
     *
     * @param username 用户名
     * @return Optional User
     */
    Optional<User> findByUsernameAndDeletedFalse(String username);

    /**
     * 检查用户名是否已存在（含已删除用户）。
     *
     * @param username 用户名
     * @return true 表示已存在
     */
    boolean existsByUsername(String username);
}
