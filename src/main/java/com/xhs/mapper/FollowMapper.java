package com.xhs.mapper;

import com.xhs.dto.FollowUserDTO;
import com.xhs.entity.Follow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface FollowMapper {

    // 关注
    int insert(Follow follow);

    // 取消关注
    int delete(@Param("followerId") Long followerId, @Param("followeeId") Long followeeId);

    // 检查是否已关注
    int exists(@Param("followerId") Long followerId, @Param("followeeId") Long followeeId);

    // 统计用户的关注数
    int countFollowing(@Param("userId") Long userId);

    // 统计用户的粉丝数
    int countFollowers(@Param("userId") Long userId);

    // 获取用户的关注列表
    List<Long> selectFollowingIds(@Param("userId") Long userId);

    // 获取用户的粉丝列表
    List<Long> selectFollowerIds(@Param("userId") Long userId);

    /**
     * 获取关注列表（含用户信息 + 是否互相关注标记）
     */
    List<FollowUserDTO> selectFollowingWithUser(@Param("userId") Long userId, @Param("currentUserId") Long currentUserId);

    /**
     * 获取粉丝列表（含用户信息 + 是否互相关注标记）
     */
    List<FollowUserDTO> selectFollowersWithUser(@Param("userId") Long userId, @Param("currentUserId") Long currentUserId);
}
