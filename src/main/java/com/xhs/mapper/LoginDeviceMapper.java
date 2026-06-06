package com.xhs.mapper;

import com.xhs.entity.LoginDevice;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface LoginDeviceMapper {

    List<LoginDevice> findByUserId(@Param("userId") Long userId);

    /** 按userId+deviceName查找（用于去重） */
    LoginDevice findByUserIdAndDeviceName(@Param("userId") Long userId, @Param("deviceName") String deviceName);

    int insert(LoginDevice device);

    int deleteById(@Param("id") Long id);

    int updateCurrentByUserId(@Param("userId") Long userId);

    /** 更新设备的活跃时间和登录IP */
    int updateActiveTime(@Param("id") Long id, @Param("loginIp") String loginIp);
}
