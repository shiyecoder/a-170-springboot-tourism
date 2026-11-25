package com.hebei.tourism.mapper;

import com.hebei.tourism.entity.User;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface UserMapper {
    User findById(Long id);
    User findByUsername(String username);
    List<User> findList(@Param("role") String role, @Param("status") Integer status, @Param("keyword") String keyword);
    int insert(User user);
    int update(User user);
    int adminUpdate(User user);
    int delete(Long id);
    int updatePassword(@Param("id") Long id, @Param("password") String password);
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
    int countByRole(String role);
}
