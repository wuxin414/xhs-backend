| 文件                     | 类型      | 字段                                                                                                | 对应接口                       |
|------------------------|---------|---------------------------------------------------------------------------------------------------|----------------------------|
| `UserLoginDTO`         | 请求      | username, password                                                                                | POST /user/login           |
| `UserRegisterDTO`      | 请求      | username, nickname, password                                                                      | POST /user/register        |
| `UserUpdateDTO`        | 请求      | nickname, bio                                                                                     | PUT /user/profile          |
| `NoteCreateDTO`        | 请求      | title, content, images                                                                            | POST /note/publish         |
| `CommentCreateDTO`     | 请求      | noteId, content, parentId                                                                         | POST /comment/publish      |
| `SendMessageDTO`       | 请求      | receiverId, content                                                                               | POST /message/send         |
| `CommentVO`            | 响应      | id, userId, content, nickname, avatar, createTime, replies                                        | GET /comment/list          |
| `FollowUserDTO`        | 响应      | id, nickname, avatar, bio, followed                                                               | GET /follow/list           |
| `FollowStatusDTO`      | 响应      | followed (boolean)                                                                                | GET /follow/status         |
| `ChatSessionDTO`       | 响应      | userId, nickname, avatar, lastMessage, lastTime, unreadCount                                      | GET /message/sessions      |
| `MessageVO`            | 响应      | id, senderId, content, createTime, isRead, senderNickname, senderAvatar                           | GET /message/chat/{userId} |
| `NotificationVO`       | 响应      | id, type, senderId, senderNickname, senderAvatar, targetId, content, isRead, createTime, timeDesc | GET /notification/list     |
| `NotificationUnreadVO` | 响应      | likeCount, followCount, commentCount, totalCount                                                  | GET /notification/unread   |
| `UserStatsDTO`         | 响应      | followingCount, followerCount, likedCount                                                         | GET /user/stats            |
| `NoteStatsDTO`         | 响应      | publicCount, privateCount, collectionCount                                                        | GET /note/stats            |

- 请求/响应分离（前端发过来的和返回的不一样）
- 前端调用 `register()` 时需要传 `{username, nickname, password}`
- `CommentVO` 包含 `nickname` 和 `avatar`（JOIN user 表获取）
- `replies` 字段用于树形评论的二级回复