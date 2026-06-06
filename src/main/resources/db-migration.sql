-- ====================================================
-- 小红书项目数据库迁移脚本
-- 添加笔记可见性(visibility) + 合集(collection)功能
-- ====================================================

-- 1. note表添加visibility字段（0=公开, 1=私密）[幂等: 列已存在则跳过]
ALTER TABLE note ADD COLUMN IF NOT EXISTS visibility INT DEFAULT 0 COMMENT '可见性: 0=公开, 1=私密';

-- 2. 创建合集表
CREATE TABLE IF NOT EXISTS collection (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '创建者用户ID',
    name VARCHAR(100) NOT NULL COMMENT '合集名称',
    description VARCHAR(500) DEFAULT '' COMMENT '合集描述',
    status INT DEFAULT 0 COMMENT '状态: 0=正常, 1=已删除',
    note_count INT DEFAULT 0 COMMENT '笔记数量',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='笔记合集表';

-- 3. 创建笔记-合集关联表
CREATE TABLE IF NOT EXISTS note_collection (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    note_id BIGINT NOT NULL COMMENT '笔记ID',
    collection_id BIGINT NOT NULL COMMENT '合集ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_note_collection (note_id, collection_id),
    INDEX idx_note_id (note_id),
    INDEX idx_collection_id (collection_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='笔记合集关联表';

-- 4. 创建浏览记录表（用户浏览笔记记录）
CREATE TABLE IF NOT EXISTS history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '浏览者用户ID',
    note_id BIGINT NOT NULL COMMENT '被浏览的笔记ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '首次浏览时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最近浏览时间',
    UNIQUE KEY uk_user_note (user_id, note_id),
    INDEX idx_user_id (user_id),
    INDEX idx_user_update (user_id, update_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='笔记浏览记录表';

-- 5. 创建关注表（用户关注关系）
CREATE TABLE IF NOT EXISTS follow (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    follower_id BIGINT NOT NULL COMMENT '关注者用户ID',
    followee_id BIGINT NOT NULL COMMENT '被关注用户ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_follower_followee (follower_id, followee_id),
    INDEX idx_follower_id (follower_id),
    INDEX idx_followee_id (followee_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户关注关系表';

-- 6. 创建收藏表（用户收藏他人笔记）
CREATE TABLE IF NOT EXISTS favorite (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '收藏者用户ID',
    note_id BIGINT NOT NULL COMMENT '被收藏的笔记ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_note (user_id, note_id),
    INDEX idx_user_id (user_id),
    INDEX idx_note_id (note_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户收藏表';

-- 7. 创建私信消息表
CREATE TABLE IF NOT EXISTS message (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sender_id BIGINT NOT NULL COMMENT '发送者用户ID',
    receiver_id BIGINT NOT NULL COMMENT '接收者用户ID',
    content TEXT NOT NULL COMMENT '消息内容',
    is_read INT DEFAULT 0 COMMENT '是否已读: 0=未读, 1=已读',
    status INT DEFAULT 0 COMMENT '状态: 0=正常, 1=已撤回',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_sender_receiver (sender_id, receiver_id),
    INDEX idx_receiver_sender (receiver_id, sender_id),
    INDEX idx_receiver_read (receiver_id, is_read)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='私信消息表';

-- 8. 创建通知表（点赞/收藏/关注/评论等互动通知）
CREATE TABLE IF NOT EXISTS notification (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    type INT NOT NULL COMMENT '通知类型: 1=赞和收藏, 2=新增关注, 3=评论和@',
    sender_id BIGINT NOT NULL COMMENT '触发通知的用户ID',
    receiver_id BIGINT NOT NULL COMMENT '接收通知的用户ID',
    target_id BIGINT COMMENT '关联目标ID（笔记ID或评论ID）',
    content VARCHAR(200) DEFAULT '' COMMENT '通知摘要文字',
    is_read INT DEFAULT 0 COMMENT '是否已读: 0=未读, 1=已读',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_receiver_type (receiver_id, type),
    INDEX idx_receiver_read (receiver_id, is_read),
    INDEX idx_type_sender_receiver (type, sender_id, receiver_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='互动通知表';

-- ====================================================
-- 设置与账号安全相关表
-- ====================================================

-- 9. 用户设置表（字体大小、深色模式等）
CREATE TABLE IF NOT EXISTS user_settings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE COMMENT '用户ID',
    font_size INT DEFAULT 0 COMMENT '字体大小: -1=小, 0=默认(中), 1=大',
    dark_mode INT DEFAULT 0 COMMENT '深色模式: 0=关闭, 1=开启',
    use_system_font INT DEFAULT 1 COMMENT '使用系统默认字体: 0=关闭, 1=开启',
    auto_refresh INT DEFAULT 1 COMMENT '自动刷新: 0=关闭, 1=开启',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户设置表';

-- 9.1 兼容旧表：添加 use_system_font 字段（幂等）
ALTER TABLE user_settings ADD COLUMN IF NOT EXISTS use_system_font INT DEFAULT 1 COMMENT '使用系统默认字体: 0=关闭, 1=开启';

-- 10. 第三方账号绑定表（QQ、微信、微博等）
CREATE TABLE IF NOT EXISTS user_bind_account (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '绑定者用户ID',
    bind_type INT NOT NULL COMMENT '绑定平台: 1=微信, 2=微博, 3=QQ',
    open_id VARCHAR(100) DEFAULT '' COMMENT '第三方平台openId',
    nickname VARCHAR(100) DEFAULT '' COMMENT '第三方昵称',
    avatar VARCHAR(500) DEFAULT '' COMMENT '第三方头像',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_bind (user_id, bind_type),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='第三方账号绑定表';

-- 11. 登录设备管理表
CREATE TABLE IF NOT EXISTS login_device (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    device_name VARCHAR(100) DEFAULT '' COMMENT '设备名称（如 iPhone 15、Chrome）',
    device_info VARCHAR(200) DEFAULT '' COMMENT '设备详细信息',
    login_ip VARCHAR(50) DEFAULT '' COMMENT '登录IP地址',
    last_active DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '最后活跃时间',
    is_current INT DEFAULT 0 COMMENT '是否当前设备: 0=否, 1=是',
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='登录设备管理表';
