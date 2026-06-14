每个 Service 接口对应一个 Impl 实现类，接口 + 实现共 24 个文件。

#### `UserService` / `UserServiceImpl`

| 方法 | 功能 | 核心逻辑 |
|------|------|----------|
| `register(UserRegisterDTO dto)` | 用户注册 | ①检查用户名是否存在 → ②BCrypt加密密码 → ③取nickname(空则默认用username) → ④insert |
| `login(UserLoginDTO dto)` | 用户登录 | ①查用户 → ②BCrypt校验密码 → ③JwtUtil生成Token → ④返回Token |
| `getUserInfo()` | 获取当前用户信息 | 从拦截器注入的ThreadLocal中获取userId → 查库 → 脱敏返回 |
| `getUserInfoById(Long userId)` | 查看他人信息 | 查库（不返回password等敏感字段） |
| `updateProfile(UserUpdateDTO dto)` | 修改个人资料 | 从ThreadLocal获取userId → update |
| `uploadAvatar(String fileName)` | 上传头像 | 更新用户avatar字段 |
| `getUserStats()` / `getUserStatsById()` | 获取统计数 | 分别查 follow表、follower表、like表 COUNT |
| `searchUsers(String keyword)` | 搜索用户 | nickname/username LIKE 模糊查询 |

- **关键设计**:
    - `LoginInterceptor` 将解析后的 userId 存入 ThreadLocal
    - `UserServiceImpl` 通过 `LoginInterceptor.getCurrentUserId()` 获取当前用户
    - 这种方式避免了每个方法都要传 userId 参数，Controller 层无需关心

#### `NoteService` / `NoteServiceImpl`

| 方法 | 功能 | 核心逻辑 |
|------|------|----------|
| `publish(NoteCreateDTO dto)` | 发布笔记 | 设置userId → insert |
| `getPublicList(int page, int size)` | 发现页列表 | PageHelper分页 → 按时间倒序 |
| `getFollowingNotes(int page, int size)` | 关注页列表 | JOIN follow表 → 只看关注用户的笔记 |
| `getNoteDetail(Long noteId)` | 笔记详情 | 查库 + 增加作者nickname/avatar |
| `getUserNotes(Long userId, int page, int size)` | 用户笔记 | 公开笔记 |
| `getMyNotes(int visibility, int page, int size)` | 我的笔记 | 按visibility筛选 |
| `getNotesByCollection(Long collectionId)` | 合集笔记 | JOIN collection_note表 |
| `searchNotes(String keyword, int page, int size)` | 搜索笔记 | LIKE模糊匹配标题或内容 |
| `setVisibility(Long noteId, int visibility)` | 设置可见性 | 只有作者本人可操作 |
| `getMyNoteStats()` | 笔记统计 | 分别COUNT公开/私密/合集数量 |
| `incrementLikeCount(Long noteId)` | 点赞计数+1 | 原子操作 |
| `decrementLikeCount(Long noteId)` | 点赞计数-1 | 原子操作 |

- **设计要点**:
    - 点赞数冗余存储在 `note.like_count` 字段，避免每次列表加载都 COUNT like表
    - `getFollowingNotes()` 通过 `WHERE user_id IN (SELECT following_id FROM follow WHERE follower_id = ?)` 实现

#### `LikeService` / `LikeServiceImpl`

| 方法 | 功能 |
|------|------|
| `toggleLike(Long noteId)` | 点赞/取消点赞（先查存在性，有则delete无则insert） |
| `getLikeStatus(Long noteId)` | 获取是否已点赞 |
| `getUserLikeStatuses(List<Long> noteIds)` | 批量查询点赞状态 |
| `getMyLikes(int page, int size)` | 我的点赞列表 |
| `countByNoteId(Long noteId)` | 点赞总数 |

- **批量查询优化**: `getUserLikeStatuses()` 使用 `SELECT note_id FROM like WHERE user_id = ? AND note_id IN (...)` 一次查询完成，返回 Set<Long> 供前端高亮已点赞笔记

#### `FavoriteService` — 收藏模块

结构与 LikeService 完全对称：toggle / status / batch status / my list / count。

#### `FollowService` / `FollowServiceImpl`

| 方法 | 功能 |
|------|------|
| `toggleFollow(Long followingId)` | 关注/取消关注（不能关注自己） |
| `getFollowStatus(Long followingId)` | 获取关注状态 |
| `getFollowingList(Long userId)` | 关注列表（含"是否已关注"状态） |
| `getFollowerList(Long userId)` | 粉丝列表（含"是否已关注"状态） |
| `countFollowing(Long userId)` | 关注数 |
| `countFollowers(Long userId)` | 粉丝数 |

- **注意**: 关注列表返回的 `FollowUserDTO` 同时包含 `followed` 字段表示**当前登录用户**是否关注了该列表中的用户

#### `CommentService` / `CommentServiceImpl`

| 方法 | 功能 | 核心逻辑 |
|------|------|----------|
| `publish(CommentCreateDTO dto)` | 发评论/回复 | parentId为null=一级评论，非null=回复 |
| `getList(Long noteId)` | 评论列表 | 查一级评论 + 每个的二级回复 |
| `delete(Long commentId)` | 删除评论 | 只能删除自己的，状态标记为DELETED(软删除) |

- **树形评论**: 先查 `parent_id IS NULL` 的一级评论，再对每个一级评论查 `parent_id = ?` 的二级回复
- **软删除**: 不物理删除，设置 `status = 1`（DELETED），前端显示"评论已删除"

#### `MessageService` / `MessageServiceImpl`

| 方法 | 功能 |
|------|------|
| `getSessions()` | 消息首页私信列表 |
| `getChatMessages(Long userId, int page, int size)` | 与某用户的聊天记录 |
| `sendMessage(SendMessageDTO dto)` | 发送消息 |
| `markAsRead(Long sessionId)` | 标记已读 |

- **会话管理**: 发送消息时自动创建/更新 ChatSession，保证 user1_id < user2_id（最小id在前，确保两人只有一个会话）

#### `NotificationService` / `NotificationServiceImpl`

| 方法 | 功能 |
|------|------|
| `getUnreadCount()` | 各类型未读数 |
| `getList(int type, int page, int size)` | 按类型筛选通知列表 |
| `markAsRead(Long id)` | 单条标记已读 |
| `markAllAsRead(int type)` | 某类型全部标记已读 |
| `sendNotification(...)` | 发送通知（内部方法，由点赞/关注等操作触发） |

- **通知类型**:
    - type=1: 赞和收藏
    - type=2: 新增关注
    - type=3: 评论和@

#### `SettingsService` / `SettingsServiceImpl`

| 方法 | 功能 |
|------|------|
| `getSettings()` | 获取用户设置 |
| `updateSettings(Settings settings)` | 更新设置 |
| `getBindAccounts()` | 获取绑定的第三方账号 |
| `bindAccount(BindAccount ba)` | 绑定第三方账号 |
| `unbindAccount(Long id)` | 解绑 |
| `getDevices()` | 登录设备列表 |
| `recordDevice(String deviceInfo)` | 记录登录设备 |
| `removeDevice(Long id)` | 移除设备 |
| `deleteAccount()` | 注销账号（软删除） |
| `checkPasswordStatus()` | 是否已设置密码 |
| `setPassword(String password)` | 设置/修改密码 |

#### 其他Service

- `FileService`: 处理图片上传，保存到 `app.upload.path` 目录，返回文件名
- `CollectionService`: 笔记合集增删改查 + 添加/移除笔记
- `HistoryService`: 浏览记录增删查
