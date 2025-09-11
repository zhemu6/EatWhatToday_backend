-- 食光社区模块数据库表
-- 美食动态相关表

-- 1. 美食动态表
CREATE TABLE food_post (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    userId BIGINT NOT NULL COMMENT '发布用户ID',
    dishesId BIGINT COMMENT '关联菜品ID（可选）',
    canteenId BIGINT NOT NULL COMMENT '食堂ID',
    title VARCHAR(128) NOT NULL COMMENT '动态标题',
    content TEXT NOT NULL COMMENT '详细评价内容',
    imageUrls JSON COMMENT '图片URL列表',
    rating TINYINT NOT NULL COMMENT '推荐指数(1-5星)',
    auditStatus TINYINT DEFAULT 0 COMMENT '审核状态：0-待审核，1-通过，2-拒绝',
    auditRemark VARCHAR(255) COMMENT '审核备注',
    auditorId BIGINT COMMENT '审核员ID',
    auditTime DATETIME COMMENT '审核时间',
    likeCount INT DEFAULT 0 COMMENT '点赞数',
    commentCount INT DEFAULT 0 COMMENT '评论数',
    favoriteCount INT DEFAULT 0 COMMENT '收藏数',
    isHot TINYINT DEFAULT 0 COMMENT '是否热门推荐',
    createTime DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updateTime DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    isDelete TINYINT DEFAULT 0 COMMENT '是否删除',
    
    INDEX idx_userId (userId),
    INDEX idx_canteenId (canteenId),
    INDEX idx_dishesId (dishesId),
    INDEX idx_auditStatus (auditStatus),
    INDEX idx_createTime (createTime),
    INDEX idx_hot (isHot)
) COMMENT '美食动态表' COLLATE = utf8mb4_unicode_ci;

-- 2. 动态点赞表
CREATE TABLE post_like (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    postId BIGINT NOT NULL COMMENT '动态ID',
    userId BIGINT NOT NULL COMMENT '用户ID',
    createTime DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    isDelete TINYINT DEFAULT 0 COMMENT '是否删除',
    
    UNIQUE KEY uk_post_user (postId, userId),
    INDEX idx_postId (postId),
    INDEX idx_userId (userId)
) COMMENT '动态点赞表' COLLATE = utf8mb4_unicode_ci;

-- 3. 动态评论表
CREATE TABLE post_comment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    postId BIGINT NOT NULL COMMENT '动态ID',
    userId BIGINT NOT NULL COMMENT '评论用户ID',
    parentId BIGINT COMMENT '父评论ID（回复功能）',
    content TEXT NOT NULL COMMENT '评论内容',
    likeCount INT DEFAULT 0 COMMENT '评论点赞数',
    createTime DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updateTime DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    isDelete TINYINT DEFAULT 0 COMMENT '是否删除',
    
    INDEX idx_postId (postId),
    INDEX idx_userId (userId),
    INDEX idx_parentId (parentId),
    INDEX idx_createTime (createTime)
) COMMENT '动态评论表' COLLATE = utf8mb4_unicode_ci;

-- 4. 动态收藏表
CREATE TABLE post_favorite (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    postId BIGINT NOT NULL COMMENT '动态ID',
    userId BIGINT NOT NULL COMMENT '用户ID',
    createTime DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    isDelete TINYINT DEFAULT 0 COMMENT '是否删除',
    
    UNIQUE KEY uk_post_user (postId, userId),
    INDEX idx_postId (postId),
    INDEX idx_userId (userId)
) COMMENT '动态收藏表' COLLATE = utf8mb4_unicode_ci;

-- 5. 榜单表
CREATE TABLE ranking (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    rankingType ENUM('weekly_dish', 'monthly_dish', 'weekly_canteen', 'monthly_canteen', 'weekly_hidden', 'monthly_hidden') NOT NULL COMMENT '榜单类型',
    targetId BIGINT NOT NULL COMMENT '目标ID（菜品ID或食堂ID）',
    targetType ENUM('dish', 'canteen', 'post') NOT NULL COMMENT '目标类型',
    rankPosition INT NOT NULL COMMENT '排名位置',
    score DECIMAL(10,2) NOT NULL COMMENT '评分',
    reason VARCHAR(255) COMMENT '推荐理由',
    statisticPeriod VARCHAR(20) NOT NULL COMMENT '统计周期（如：2024-W36）',
    likeCount INT DEFAULT 0 COMMENT '点赞数',
    favoriteCount INT DEFAULT 0 COMMENT '收藏数',
    postCount INT DEFAULT 0 COMMENT '相关动态数',
    createTime DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    isDelete TINYINT DEFAULT 0 COMMENT '是否删除',
    
    INDEX idx_ranking_type (rankingType),
    INDEX idx_period (statisticPeriod),
    INDEX idx_target (targetId, targetType),
    INDEX idx_rank_position (rankPosition)
) COMMENT '榜单表' COLLATE = utf8mb4_unicode_ci;

-- 6. 评论点赞表
CREATE TABLE comment_like (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    commentId BIGINT NOT NULL COMMENT '评论ID',
    userId BIGINT NOT NULL COMMENT '用户ID',
    createTime DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    isDelete TINYINT DEFAULT 0 COMMENT '是否删除',
    
    UNIQUE KEY uk_comment_user (commentId, userId),
    INDEX idx_commentId (commentId),
    INDEX idx_userId (userId)
) COMMENT '评论点赞表' COLLATE = utf8mb4_unicode_ci;