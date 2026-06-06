package com.xhs.mapper;

import com.xhs.dto.NoteDetailVO;
import com.xhs.entity.Note;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface NoteMapper {

    Note selectById(Long id);

    // 新增笔记
    int insert(Note note);

    // 修改笔记
    int update(Note note);

    // 更新点赞数
    int updateLikeCount(@Param("id") Long id, @Param("count") int count);

    // 逻辑删除/状态修改
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    // 更新笔记可见性（公开/私密）
    int updateVisibility(@Param("id") Long id, @Param("visibility") Integer visibility);

    // 分页查询笔记列表（仅正常状态，按时间倒序，关联用户昵称头像）
    List<NoteDetailVO> selectList();

    // 根据笔记ID查询详情（关联用户昵称、头像）
    NoteDetailVO selectDetailById(Long id);

    // 搜索笔记（根据标题或内容模糊匹配）
    List<NoteDetailVO> searchByKeyword(String keyword);

    // 汇总指定用户所有笔记的点赞总数
    int sumLikeCountByUserId(Long userId);

    // 查询指定用户的笔记列表（含可见性，按时间倒序）
    List<NoteDetailVO> selectByUserId(@Param("userId") Long userId);

    // 查询指定用户的笔记列表（按可见性筛选）
    List<NoteDetailVO> selectByUserIdAndVisibility(@Param("userId") Long userId, @Param("visibility") Integer visibility);

    // 查询指定合集下的笔记列表
    List<NoteDetailVO> selectByCollectionId(@Param("collectionId") Long collectionId);

    // 查询指定用户的笔记数量（按可见性统计）
    int countByUserIdAndVisibility(@Param("userId") Long userId, @Param("visibility") Integer visibility);

    // 根据关注用户ID列表查询公开笔记（关联用户昵称头像，按时间倒序）
    List<NoteDetailVO> selectByUserIds(@Param("userIds") List<Long> userIds);
}