package com.parking.mapper;

import com.parking.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserMapper {
    User selectByUsername(@Param("username") String username);
    User selectById(@Param("id") Long id);
    int insert(User user);
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
    List<User> selectAll(@Param("username") String username, @Param("role") String role);
}
