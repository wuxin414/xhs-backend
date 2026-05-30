=====本项目遵循Git提交信息的标记=====
feat：新增功能
fix：修复 bug
docs：只改文档、注释、readme
style：调格式、空格、换行，不改逻辑
refactor：重构代码（改结构不改功能）
chore：构建 / 依赖 / 配置文件改动


=====项目总框架=====
com.xhs
├── config        # 配置类包
│   ├── CorsConfig       跨域配置
│   ├── JwtConfig        JWT密钥配置
│   ├── PasswordEncoder  BCrypt密码加密
│   └── WebConfig        拦截器、跨域统一配置
├── entity        # 数据库实体（user、note、comment、like 实体类）
├── mapper        # Mapper接口 操作数据库
├── service       # 业务层接口
│   └── impl      # 业务层实现类
├── controller    # 接口层 写登录/注册/笔记/点赞接口
├── interceptor   # 登录Token拦截器
└── common        # 公共模块（核心！）
    ├── enums     # 枚举 NoteStatus、CommentStatus、ResultCode
    ├── exception # 全局异常处理
    ├── util      # 工具类 JwtUtil、DateUtil
    ├── Result    # 统一返回对象 Result<T>
    └── PageResult # 统一分页返回对象