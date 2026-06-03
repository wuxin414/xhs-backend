=====本项目遵循Git提交信息的标记=====
feat：新增功能
fix：修复 bug
docs：文档 / 注释修改
style：格式、空格、分号等（不改逻辑）
refactor：重构（既不是 feat 也不是 fix）
perf：性能优化
test：新增 / 修改测试用例（单元测试、集成测试）
build：构建系统、依赖、打包配置变更（如 pom.xml、gradle、npm 依赖）
ci：CI 配置文件、脚本变更（GitHub Actions、Jenkins、GitLab CI）
chore：其他杂项（不影响 src、test 的改动）


=====项目总框架=====
├── readme.txt                          # 项目说明与开发任务文档
├── main/java/com/xhs/
│   ├── XhsBackendApplication.java      # Spring Boot 启动类
│   ├── config/                         # 配置模块（5个类）
│   │   ├── CorsConfig.java             # 跨域配置
│   │   ├── JwtConfig.java              # JWT 密钥配置
│   │   ├── PasswordEncoderConfig.java  # BCrypt 密码加密
│   │   ├── SecurityConfig.java         # Spring Security 配置
│   │   └── WebConfig.java              # 拦截器注册 & 静态资源映射
│   ├── entity/                         # 实体类（4个）
│   │   ├── User.java                   # 用户
│   │   ├── Note.java                   # 笔记
│   │   ├── Comment.java                # 评论
│   │   └── Like.java                   # 点赞
│   ├── dto/                            # 数据传输对象（2个）
│   │   ├── UserLoginDTO.java
│   │   └── UserRegisterDTO.java
│   ├── mapper/                         # MyBatis Mapper（4个）
│   │   ├── UserMapper.java
│   │   ├── NoteMapper.java
│   │   ├── CommentMapper.java
│   │   └── LikeMapper.java
│   ├── service/                        # 业务层（5个接口 + 5个实现）
│   │   ├── UserService.java / impl/UserServiceImpl.java       ✅ 已实现
│   │   ├── NoteService.java / impl/NoteServiceImpl.java       ⬜ 空骨架
│   │   ├── CommentService.java / impl/CommentServiceImpl.java ⬜ 空骨架
│   │   ├── LikeService.java / impl/LikeServiceImpl.java       ⬜ 空骨架
│   │   └── FileService.java / impl/FileServiceImpl.java       ✅ 已实现
│   ├── controller/                     # 控制器（5个）
│   │   ├── UserController.java         ✅ 注册/登录/用户信息
│   │   ├── NoteController.java         ⬜ 空骨架
│   │   ├── CommentController.java      ⬜ 空骨架
│   │   ├── LikeController.java         ⬜ 空骨架
│   │   └── FileController.java         ✅ 图片上传
│   ├── interceptor/
│   │   └── LoginInterceptor.java       # JWT 登录拦截器
│   └── common/                         # 公共模块
│       ├── Result.java                 # 统一响应体
│       ├── PageResult.java             # 分页响应体
│       ├── enums/                      # 枚举（ResultCode, NoteStatus, CommentStatus）
│       ├── exception/                  # 异常处理（BusinessException, GlobalExceptionHandler）
│       └── util/                       # 工具类（JwtUtil, DateUtil）
├── main/resources/
│   ├── application.yml                 # 主配置
│   └── mapper/                         # MyBatis XML（4个）
└── test/java/com/xhs/
    ├── XhsBackendApplicationTests.java
    └── test.http                       # HTTP 测试用例


=====开发任务=====
第 1 阶段：基础公共架构（先搭骨架，再写业务）
1.完善 MyBatis 配置     ✅
    检查 application.yml 里 mapper-locations、type-aliases-package 配置正确。
2.编写 4 个 类 和对应的 Mapper 接口 + 对应 XML 文件     ✅
    User、Note、Comment、Like 各一套，基础 CRUD 先写好。
3.创建 common 公共模块     ✅
    统一返回类 Result<T>
    分页返回类 PageResult
    全局异常处理器 GlobalExceptionHandler
4.创建枚举类     ✅
    按 PDF 要求：NoteStatus、CommentStatus、ResultCode 状态枚举（替代魔法值）。
5.配置类编写     ✅
    跨域配置 CorsConfig
    密码加密 PasswordEncoder（BCrypt）
    Web 全局配置 WebConfig

第 2 阶段：工具 & 认证基础
6.工具类开发     ✅
    JwtUtil（生成 / 解析 Token）、日期工具类。
7.登录拦截器     ✅
    编写 LoginInterceptor，校验请求头 Token，未登录拦截。
8.拦截器注册     ✅
    在 WebConfig 把拦截器加入拦截链，配置放行接口（登录、注册）。

第 3 阶段：业务层基础架构
9.Service 接口 + ServiceImpl 实现类     ✅
    四个实体对应：UserService、NoteService、CommentService、LikeService，先注入 Mapper。
10.Controller 基础骨架     ✅
    创建四个 Controller，绑定请求路径，注入 Service。

第 4 阶段：用户模块（先做登录注册，所有功能依赖它）
11.注册功能     ✅
    密码 BCrypt 加密、账号唯一性校验、写入用户表。
12.登录功能     ✅
    账号密码校验、生成 JWT Token、返回用户信息 + Token。
13.用户信息查询 / 个人中心     ✅
    根据 Token 获取当前登录用户 ID，查询用户资料。

第 5 阶段：笔记核心模块
14.图片上传功能     ✅
    接收 MultipartFile、保存图片、返回 URL（适配笔记多图逗号分隔）。
15.发布笔记     ✅
    关联用户 ID、保存标题 / 内容 / 图片 URL、默认状态正常。
16.笔记分页列表（瀑布流）     ✅
    集成分页插件，实现首页笔记分页查询。
17.笔记详情     ✅
    根据 ID 查询笔记详情、关联发布人昵称头像。

第 6 阶段：评论 & 回复模块（逻辑删除）
18.一级评论发布     ✅
    绑定笔记 ID、父评论 ID=0。
19.子评论回复     ✅
    支持回复评论，parentId 关联父评论 ID。
20.评论逻辑删除     ✅
    不物理删除，只修改 status=1，列表不展示已删除评论。
21.笔记评论分页查询     ✅
    查询当前笔记所有一级评论 + 对应子回复。

第 7 阶段：点赞核心业务（面试重点，事务保证）
22.点赞 / 取消点赞核心逻辑     ✅
    用 @Transactional 事务：
        未点赞：插入点赞记录 + 笔记点赞数 + 1
        已点赞：删除点赞记录 + 笔记点赞数 - 1
23.唯一性控制     ✅
    利用数据库 user_id+note_id 联合唯一索引，防止重复点赞。
24.查询是否已点赞     ✅
    前端展示点赞高亮状态接口。

第 8 阶段：收尾完善 & 测试
25.所有接口异常兜底     ✅
    业务异常抛出自定义异常，全局异常统一返回 Result。
26.Postman 全接口测试     ✅
    逐个测注册、登录、发笔记、点赞、评论、分页。



===== 重大问题记录 =====
1.个人中心里笔记界面与数据库中笔记信息进行同步，后端报错
# 问题原因：
MyBatis 内置将 Collection 注册为 java.util.Collection 的别名。
实体类也叫 Collection 时，MyBatis 扫描实体类时尝试注册同名别名，直接抛出 The alias 'Collection' is already mapped to the value 'java.util.Collection'，
导致 sqlSessionFactory 创建失败，整个 Spring 容器启动崩溃。
# 修复方案：
将实体类 Collection 重命名为 NoteAlbum（数据库表名 collection 不变）：

2.写关注的时候点进笔记出现白屏
# 根本原因分析：
之前 NoteDetail.tsx 使用多个 useCallback 互相依赖，特别是 loadNote 依赖了定义在后面的 loadFollowStatus，导致 React hooks 依赖链断裂。这会造成：
loadNote 每次渲染重新创建
useEffect 不断重新触发
可能造成无限渲染循环，React 直接停止渲染 → 白屏
# 修复方案：
将分散的 useCallback 合并为单个 useEffect，所有数据加载在同一个异步函数中串行执行，使用 cancelled 标志防止组件卸载后的状态更新。现在刷新前端页面即可正常显示笔记详情。