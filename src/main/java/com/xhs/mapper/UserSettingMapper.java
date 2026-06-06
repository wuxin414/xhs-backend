package com.xhs.mapper;

import com.xhs.entity.UserSetting;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserSettingMapper {

    UserSetting findByUserId(@Param("userId") Long userId);

    int insert(UserSetting userSetting);

    int updateByUserId(@Param("userId") Long userId, @Param("fontSize") Integer fontSize,
                       @Param("darkMode") Integer darkMode, @Param("useSystemFont") Integer useSystemFont,
                       @Param("autoRefresh") Integer autoRefresh);
}
