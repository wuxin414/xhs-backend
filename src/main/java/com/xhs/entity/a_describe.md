| 实体类              | 表名              | 核心字段                                                                                          | 说明                 |
|------------------|-----------------|-----------------------------------------------------------------------------------------------|--------------------|
| `User`           | user            | id, username, password, nickname, avatar, bio, create_time, update_time                       | 用户表                |
| `Note`           | note            | id, user_id, title, content, images, like_count, status, visibility, create_time, update_time | 笔记表                |
| `Comment`        | comment         | id, note_id, user_id, content, parent_id, status, create_time                                 | 评论表（parent_id支持回复） |
| `Like`           | `like`          | id, user_id, note_id, create_time                                                             | 点赞表                |
| `Favorite`       | favorite        | id, user_id, note_id, create_time                                                             | 收藏表                |
| `Follow`         | follow          | id, follower_id, following_id, create_time                                                    | 关注关系表              |
| `ChatSession`    | chat_session    | id, user1_id, user2_id, last_message, last_time                                               | 聊天会话表              |
| `Message`        | message         | id, sender_id, receiver_id, session_id, content, is_read, status, create_time                 | 私信消息表              |
| `Notification`   | notification    | id, user_id, type, sender_id, target_id, content, is_read, create_time                        | 通知表                |
| `Collection`     | collection      | id, user_id, name, description, status, create_time                                           | 笔记合集表              |
| `CollectionNote` | collection_note | id, collection_id, note_id, sort_order                                                        | 合集-笔记关联表           |
| `History`        | history         | id, user_id, note_id, create_time                                                             | 浏览记录表              |
| `Settings`       | settings        | id, user_id, font_size, system_font, dark_mode, auto_refresh                                  | 用户设置表              |
| `BindAccount`    | bind_account    | id, user_id, platform, platform_id                                                            | 第三方账号绑定            |


- 主键统一使用自增 `id` (BIGINT)
- 时间戳使用 `LocalDateTime`，MyBatis 自动映射
- 使用 Lombok `@Data` 自动生成 getter/setter/toString
- `Note.images` 存储逗号分隔的图片文件名，不是完整路径
- `Comment.parent_id` 为 NULL 表示一级评论，非NULL表示回复（树形结构）
- `ChatSession` 用 user1_id/user2_id 双用户标识，最小id在前以保证唯一性