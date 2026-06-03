package com.xhs.mapper;

import com.xhs.dto.NoteDetailVO;
import com.xhs.entity.Note;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface NoteMapper {

    Note selectById(Long id);

    // 新增笔记
    int insert(Note note);

    // 修改笔记
    int update(Note note);

    // 更新点赞数
    int updateLikeCount(Long id, int count);

    // 逻辑删除/状态修改
    int updateStatus(Long id, Integer status);

    // 分页查询笔记列表（仅正常状态，按时间倒序，关联用户昵称头像）
    List<NoteDetailVO> selectList();

    // 根据笔记ID查询详情（关联用户昵称、头像）
    NoteDetailVO selectDetailById(Long id);

    // 搜索笔记（根据标题或内容模糊匹配）
    List<NoteDetailVO> searchByKeyword(String keyword);

    // 汇总指定用户所有笔记的点赞总数
    int sumLikeCountByUserId(Long userId);
}