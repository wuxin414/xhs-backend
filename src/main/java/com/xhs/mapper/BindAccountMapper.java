package com.xhs.mapper;

import com.xhs.entity.BindAccount;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface BindAccountMapper {

    List<BindAccount> findByUserId(@Param("userId") Long userId);

    BindAccount findByUserIdAndType(@Param("userId") Long userId, @Param("bindType") Integer bindType);

    int insert(BindAccount bindAccount);

    int deleteByUserIdAndType(@Param("userId") Long userId, @Param("bindType") Integer bindType);
}
