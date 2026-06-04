package com.xhs.mapper;

import com.xhs.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface UserMapper {

    // 根据id查询
    User selectById(Long id);

    // 根据用户名查询（登录/注册查重用）
    User selectByUsername(String username);

    // 新增用户
    int insert(User user);

    // 修改用户
    int update(User user);

    // 删除用户
    int deleteById(Long id);

    // 查询所有用户
    List<User> selectList();

    // 搜索用户：根据昵称模糊匹配
    List<User> searchByKeyword(@Param("keyword") String keyword);
}