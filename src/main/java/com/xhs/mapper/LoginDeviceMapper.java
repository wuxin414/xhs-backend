package com.xhs.mapper;

import com.xhs.entity.LoginDevice;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface LoginDeviceMapper {

    List<LoginDevice> findByUserId(@Param("userId") Long userId);

    int insert(LoginDevice device);

    int deleteById(@Param("id") Long id);

    int updateCurrentByUserId(@Param("userId") Long userId);
}
