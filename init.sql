       -- DokiTV 数据库初始化脚本

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
    `user_id` BIGINT NOT NULL PRIMARY KEY COMMENT '用户ID',
    `phone` VARCHAR(20) COMMENT '手机号',
    `email` VARCHAR(100) COMMENT '邮箱',
    `password` VARCHAR(255) COMMENT '密码',
    `nickname` VARCHAR(50) COMMENT '用户昵称',
    `avatar` VARCHAR(500) COMMENT '用户头像',
    `gender` INT DEFAULT 0 COMMENT '性别 0男 1女',
    `description` VARCHAR(500) COMMENT '个性签    名',
    `state` VARCHAR(20) DEFAULT 'active' COMMENT '账号状态',
    `role` VARCHAR(20) DEFAULT 'user' COMMENT '账号角色',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_delete` INT DEFAULT 0 COMMENT '是否删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 用户统计表
CREATE TABLE IF NOT EXISTS `user_stats` (
    `user_id` BIGINT NOT NULL PRIMARY KEY COMMENT '用户ID',
    `followers` INT DEFAULT 0 COMMENT '粉丝数',
    `following` INT DEFAULT 0 COMMENT '关注数',
    `video_count` INT DEFAULT 0 COMMENT '视频数',
    `coin_count` INT DEFAULT 0 COMMENT '硬币数',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_delete` INT DEFAULT 0 COMMENT '是否删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户统计表';

-- 分类表
CREATE TABLE IF NOT EXISTS `category` (
    `category_id` INT NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '分类ID',
    `category_name` VARCHAR(50) NOT NULL COMMENT '分类名',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分类表';

-- 视频表
CREATE TABLE IF NOT EXISTS `video` (
    `video_id` BIGINT NOT NULL PRIMARY KEY COMMENT '视频ID',
    `file_url` VARCHAR(500) COMMENT '文件URL',
    `cover_url` VARCHAR(500) COMMENT '封面URL',
    `user_id` BIGINT COMMENT '投稿用户ID',
    `title` VARCHAR(200) COMMENT '标题',
    `type` INT DEFAULT 1 COMMENT '类型 1自制 2转载',
    `duration` DOUBLE COMMENT '播放时长(秒)',
    `category_id` INT COMMENT '分类ID',
    `tags` VARCHAR(500) COMMENT '标签',
    `description` TEXT COMMENT '简介',
    `status` INT DEFAULT 1 COMMENT '状态 0下架 1审核中 2已发布',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_delete` INT DEFAULT 0 COMMENT '删除标记'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='视频表';

-- 视频统计表
CREATE TABLE IF NOT EXISTS `video_stats` (
    `video_id` BIGINT NOT NULL PRIMARY KEY COMMENT '视频ID',
    `view_count` INT DEFAULT 0 COMMENT '播放量',
    `bullet_count` INT DEFAULT 0 COMMENT '弹幕数',
    `like_count` INT DEFAULT 0 COMMENT '点赞数',
    `coin_count` INT DEFAULT 0 COMMENT '投币数',
    `favorite_count` INT DEFAULT 0 COMMENT '收藏数',
    `comment_count` INT DEFAULT 0 COMMENT '评论量',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_delete` INT DEFAULT 0 COMMENT '删除标记'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='视频统计表';

-- 弹幕表
CREATE TABLE IF NOT EXISTS `bullet` (
    `bullet_id` BIGINT NOT NULL PRIMARY KEY COMMENT '弹幕ID',
    `video_id` BIGINT COMMENT '视频ID',
    `user_id` BIGINT COMMENT '用户ID',
    `content` VARCHAR(500) COMMENT '弹幕内容',
    `color` VARCHAR(10) DEFAULT 'FFFFFF' COMMENT '弹幕颜色',
    `playback_time` DOUBLE COMMENT '弹幕所在视频时间点',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='弹幕表';

-- 关注表
CREATE TABLE IF NOT EXISTS `follow` (
    `follow_id` BIGINT NOT NULL PRIMARY KEY COMMENT '关注ID',
    `user_id` BIGINT COMMENT '用户ID',
    `creator_id` BIGINT COMMENT '被关注用户ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='关注表';

-- 点赞表
CREATE TABLE IF NOT EXISTS `like` (
    `like_id` BIGINT NOT NULL PRIMARY KEY COMMENT '点赞ID',
    `video_id` BIGINT COMMENT '视频ID',
    `user_id` BIGINT COMMENT '用户ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='点赞表';

-- 收藏表
CREATE TABLE IF NOT EXISTS `favorite` (
    `favorite_id` BIGINT NOT NULL PRIMARY KEY COMMENT '收藏ID',
    `video_id` BIGINT COMMENT '视频ID',
    `user_id` BIGINT COMMENT '用户ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏表';

-- 投币表
CREATE TABLE IF NOT EXISTS `coin` (
    `coin_id` BIGINT NOT NULL PRIMARY KEY COMMENT '投币ID',
    `video_id` BIGINT COMMENT '视频ID',
    `user_id` BIGINT COMMENT '用户ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='投币表';

-- 评论表
CREATE TABLE IF NOT EXISTS `comment` (
    `comment_id` BIGINT NOT NULL PRIMARY KEY COMMENT '评论ID',
    `video_id` BIGINT COMMENT '视频ID',
    `user_id` BIGINT COMMENT '评论用户ID',
    `parent_comment_id` BIGINT COMMENT '父评论ID',
    `content` TEXT COMMENT '评论内容',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论表';

-- 文件表
CREATE TABLE IF NOT EXISTS `file` (
    `file_id` BIGINT NOT NULL PRIMARY KEY COMMENT '文件ID',
    `file_hash` VARCHAR(100) COMMENT '文件哈希值',
    `file_url` VARCHAR(500) COMMENT '文件URL',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_delete` INT DEFAULT 0 COMMENT '删除标记'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件表';

-- 插入默认分类
INSERT INTO `category` (`category_name`) VALUES 
('动画'), ('音乐'), ('游戏'), ('科技'), ('生活'), ('娱乐'), ('影视'), ('知识');
