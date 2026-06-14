MyBatis Mapper 采用 **接口 + XML** 混合模式。每个接口对应 `resources/mapper/` 下一份 XML。

| Mapper接口               | 主要方法                                                                                                                                                                                                                                              |
|------------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `UserMapper`           | `selectByUsername()`, `selectById()`, `insert()`, `updateProfile()`, `updateAvatar()`, `updatePassword()`                                                                                                                                         |
| `NoteMapper`           | `insert()`, `selectById()`, `selectPublicList()`, `selectFollowingList()`, `selectByUserId()`, `selectByCollection()`, `updateVisibility()`, `incrementLikeCount()`, `decrementLikeCount()`, `searchByTitle()`, `searchByContent()`, `getStats()` |
| `CommentMapper`        | `insert()`, `selectByNoteId()`, `selectReplies()`, `deleteById()`, `countByNoteId()`                                                                                                                                                              |
| `LikeMapper`           | `insert()`, `delete()`, `selectByUserAndNote()`, `selectUserLikes()`, `countByNoteId()`                                                                                                                                                           |
| `FavoriteMapper`       | `insert()`, `delete()`, `selectByUserAndNote()`, `selectUserFavorites()`, `countByUserId()`                                                                                                                                                       |
| `FollowMapper`         | `insert()`, `delete()`, `selectByFollowerAndFollowing()`, `selectFollowingList()`, `selectFollowerList()`, `countFollowing()`, `countFollowers()`                                                                                                 |
| `MessageMapper`        | `insert()`, `selectBySession()`, `selectUnreadCount()`, `markAsRead()`                                                                                                                                                                            |
| `ChatSessionMapper`    | `selectByUser()`, `upsert()`, `updateLastMessage()`                                                                                                                                                                                               |
| `NotificationMapper`   | `insert()`, `selectByUserId()`, `selectUnreadCountByType()`, `markAsRead()`, `markAllAsRead()`                                                                                                                                                    |
| `CollectionMapper`     | `insert()`, `update()`, `delete()`, `selectByUserId()`                                                                                                                                                                                            |
| `CollectionNoteMapper` | `insert()`, `delete()`, `selectByCollection()`, `selectNoteCollectionIds()`                                                                                                                                                                       |
| `HistoryMapper`        | `insert()`, `selectByUserId()`, `deleteByUserId()`                                                                                                                                                                                                |
| `SettingsMapper`       | `selectByUserId()`, `insert()`, `update()`                                                                                                                                                                                                        |
| `BindAccountMapper`    | `selectByUserId()`, `insert()`, `delete()`                                                                                                                                                                                                        |

- **XML 映射特点**:
    - 使用 `<resultMap>` 处理驼峰命名与下划线字段的映射
    - 分页查询结合 PageHelper 插件（`PageHelper.startPage()` + select 后自动注入 total）
    - 复杂查询（如需 JOIN user 表获取 nickname/avatar）在 XML 中写关联查询
    - `NoteMapper.searchByTitle()` / `.searchByContent()` 使用 `LIKE` 模糊查询
    - 点赞/收藏的 toggle 操作由 Service 层先查再决定 insert 还是 delete