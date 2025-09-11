# 数据库初始化
# @author <a href="https://github.com/liyupi">程序员鱼皮</a>
# @from <a href="https://yupi.icu">编程导航知识星球</a>

-- 创建库
create database if not exists eWhat;

-- 切换库
use eWhat;

-- 1.用户表
create table if not exists user
(
    id           bigint auto_increment comment 'id' primary key,
    userAccount  varchar(256)                           not null comment '账号',
    userPassword varchar(512)          default '12345678'                  not null comment '密码',
    unionId      varchar(256)                           null comment '微信开放平台id',
    mpOpenId     varchar(256)                           null comment '小程序openId',
    userName     varchar(256)                           null comment '用户昵称',
    userAvatar   varchar(1024)                          null comment '用户头像',
    userProfile  varchar(512)                           null comment '用户简介',
    userRole     varchar(256) default 'user'            not null comment '用户角色：user/admin/ban',
    schoolId     int comment '所属学校ID',
    points       int          default 0 comment '用户积分',
    createTime   datetime     default CURRENT_TIMESTAMP not null comment '创建时间',
    updateTime   datetime     default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    isDelete     tinyint      default 0                 not null comment '是否删除',
    index idx_schoolId (schoolId),
    index idx_unionId (unionId)
) comment '用户' collate = utf8mb4_unicode_ci;


-- 2.学校表
create table if not exists school
(
    id         bigint auto_increment comment 'id' primary key,
    name       VARCHAR(128)                       NOT NULL UNIQUE COMMENT '学校名称',
    code       VARCHAR(64)                        NOT NULL UNIQUE COMMENT '学校代码',
    status     TINYINT  DEFAULT 1 COMMENT '状态：1-启用，0-禁用',

    createTime datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    updateTime datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    isDelete   tinyint  default 0                 not null comment '是否删除'
) comment '学校表' collate = utf8mb4_unicode_ci;

-- 3. 食堂表
create table if not exists canteen
(
    id           bigint auto_increment comment 'id' primary key,
    schoolId     BIGINT                             not null comment '所属学校ID',
    name         VARCHAR(64)                        NOT NULL COMMENT '食堂名称',
    description  TEXT COMMENT '食堂描述',
    location     VARCHAR(255) COMMENT '食堂位置',
    openingHours VARCHAR(128) COMMENT '营业时间',
    status       TINYINT  DEFAULT 1 COMMENT '状态：1-营业，0-停业',

    createTime   datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    updateTime   datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    isDelete     tinyint  default 0                 not null comment '是否删除',

    INDEX idx_schoolId (schoolId)
) comment '食堂表' collate = utf8mb4_unicode_ci;


-- 4.菜品表
create table if not exists dishes
(
    id          bigint auto_increment comment 'id' primary key,
    canteenId   bigint                                not null comment '所属食堂ID',
    name        varchar(128)                       not null comment '菜品名称',
    description text comment '菜品描述',
    price       int COMMENT '价格',
    location    varchar(128) comment '售卖位置（如：一楼2号窗口）',
    status      TINYINT  DEFAULT 1 COMMENT '状态：1-启用，0-禁用',

    createTime  datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    updateTime  datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    isDelete    tinyint  default 0                 not null comment '是否删除',

    INDEX idx_canteenId (canteenId)
) comment '菜品表' collate = utf8mb4_unicode_ci;

-- 5.商品表
create table if not exists product
(
    id             bigint auto_increment comment 'id' primary key,
    name           VARCHAR(128)                       NOT NULL COMMENT '商品名称',
    description    TEXT COMMENT '商品描述',
    imageUrl       VARCHAR(512) COMMENT '商品图片URL',
    pointsRequired INT                                NOT NULL COMMENT '兑换所需积分',
    stockQuantity  INT      DEFAULT 0 COMMENT '库存数量，-1表示无限库存',
    status         TINYINT  DEFAULT 1 COMMENT '状态：1-上架，0-下架',

    createTime     datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    updateTime     datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    isDelete       tinyint  default 0                 not null comment '是否删除',

    INDEX idx_points (pointsRequired),
    INDEX idx_status (status)
) COMMENT ='商品表' collate = utf8mb4_unicode_ci;



-- 6. 兑换订单表
create table if not exists exchange_order
(
    id          bigint auto_increment comment 'id' primary key,
    orderNo     VARCHAR(32) UNIQUE                 NOT NULL COMMENT '订单号',
    userId      bigint                                NOT NULL COMMENT '用户ID',
    productId   bigint                                NOT NULL COMMENT '商品ID',
    productName VARCHAR(100)                       NOT NULL COMMENT '商品名称（冗余字段，防止商品删除后无法查看）',
    pointsUsed  INT                                NOT NULL COMMENT '使用积分',

    quantity    INT      DEFAULT 1 COMMENT '兑换数量',
    status      TINYINT  DEFAULT 1 COMMENT '订单状态：1-待处理，2-已接受，3-已完成，4-已取消',
    contactInfo JSON COMMENT '联系信息（姓名、电话、地址等）',
    schoolId    BIGINT COMMENT '用户所在学校ID',
    remark      TEXT COMMENT '备注信息',
    secretKey   VARCHAR(32) UNIQUE                 NOT NULL COMMENT '密钥值，用于兑换商品',
    processedAt TIMESTAMP                          NULL COMMENT '处理时间',
    completedAt TIMESTAMP                          NULL COMMENT '完成时间',

    createTime  datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    updateTime  datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    isDelete    tinyint  default 0                 not null comment '是否删除',

    INDEX idx_userId (userId),
    INDEX idx_schoolId (schoolId),
    INDEX idx_productId (productId),
    INDEX idx_status (status),
    INDEX idx_orderNo (orderNo)
) COMMENT ='兑换订单表' collate = utf8mb4_unicode_ci;



-- 7. 签到记录表
create table if not exists sign_record
(
    id             bigint auto_increment comment 'id' primary key,
    userId         bigint                                NOT NULL COMMENT '用户ID',
    signDate       DATE                               NOT NULL COMMENT '签到日期',
    pointsEarned   INT      DEFAULT 10 COMMENT '获得积分',
    isContinuous   TINYINT  DEFAULT 0 COMMENT '是否是连续签到 如果是连续签到 就是1 否则是0',
    continuousDays INT      DEFAULT 1 COMMENT '连续签到天数',
    bonusPoints    INT      DEFAULT 0 COMMENT '连续签到奖励积分',
    createTime     datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    isDelete       tinyint  default 0                 not null comment '是否删除',
    UNIQUE KEY uk_user_date (userId, signDate),
    INDEX idx_signDate (signDate)
) COMMENT ='签到记录表' collate = utf8mb4_unicode_ci;

-- 8. 积分变更记录表
create table if not exists points_record
(
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    userId       bigint NOT NULL,
    changePoints INT    NOT NULL COMMENT '变动积分（正为增加，负为减少）',
    sourceType   ENUM ('sign', 'exchange', 'lottery', 'admin') COMMENT '来源：签到、兑换、抽奖、管理员操作',
    sourceId     BIGINT COMMENT '关联来源ID（如签到记录ID、订单ID等）',
    createTime   DATETIME DEFAULT CURRENT_TIMESTAMP,
    isDelete     TINYINT  DEFAULT 0,
    INDEX idx_userId (userId)
) COMMENT '积分变动记录表';


-- 插入测试数据
INSERT INTO school (name, code)
VALUES ('北京大学', '100'),
       ('清华大学', '200');

INSERT INTO canteen (schoolId, name, description, location, openingHours)
VALUES (1, '学一食堂', '北京大学第一食堂', '学一楼', '06:30-21:00'),
       (1, '学五食堂', '北京大学第五食堂', '学五楼', '06:30-21:00'),
       (2, '紫荆园食堂', '清华大学紫荆园食堂', '紫荆公寓区', '06:30-21:00');

INSERT INTO dishes (canteenId, name, description, price )
VALUES (1, '宫保鸡丁', '经典川菜，鸡肉嫩滑，花生香脆', 12.00),
       (1, '麻婆豆腐', '四川传统名菜，麻辣鲜香', 8.00),
       (1, '西红柿鸡蛋', '家常菜，酸甜可口', 6.00),
       (2, '红烧肉', '传统名菜，肥而不腻', 15.00),
       (2, '青椒土豆丝', '清爽素菜，脆嫩可口', 5.00),
       (3, '糖醋里脊', '酸甜可口的经典菜品', 14.00);

INSERT INTO product (name, description, pointsRequired, stockQuantity)
VALUES ('星巴克咖啡券', '可在校内星巴克使用', 500, 100),
       ('食堂代金券10元', '可在任意食堂使用', 300, -1),
       ('精美笔记本', '学校定制笔记本', 200, 50),
       ('校园一卡通充值券20元', '自动充值到一卡通', 600, -1);

-- 修改数据库字符集为utf8
ALTER DATABASE ewhat CHARACTER SET utf8 COLLATE utf8_general_ci;

-- 重新创建表使用utf8字符集
DROP TABLE IF EXISTS exchange_order;


-- 删除现有表
DROP TABLE IF EXISTS exchange_order;

-- 重新创建表，将contactInfo改为TEXT类型
CREATE TABLE exchange_order (
                                id          bigint auto_increment comment 'id' primary key,
                                orderNo     VARCHAR(32) UNIQUE                 NOT NULL COMMENT '订单号',
                                userId      bigint                                NOT NULL COMMENT '用户ID',
                                productId   bigint                                NOT NULL COMMENT '商品ID',
                                productName VARCHAR(100)                       NOT NULL COMMENT '商品名称',
                                pointsUsed  INT                                NOT NULL COMMENT '使用积分',
                                quantity    INT      DEFAULT 1 COMMENT '兑换数量',
                                status      TINYINT  DEFAULT 1 COMMENT '订单状态',
                                contactInfo TEXT COMMENT '联系信息（JSON字符串）',
                                schoolId    BIGINT COMMENT '用户所在学校ID',
                                remark      TEXT COMMENT '备注信息',
                                secretKey   VARCHAR(32) UNIQUE                 NOT NULL COMMENT '密钥值',
                                processedAt TIMESTAMP                          NULL COMMENT '处理时间',
                                completedAt TIMESTAMP                          NULL COMMENT '完成时间',
                                createTime  datetime default CURRENT_TIMESTAMP not null comment '创建时间',
                                updateTime  datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
                                isDelete    tinyint  default 0                 not null comment '是否删除',

                                INDEX idx_userId (userId),
                                INDEX idx_schoolId (schoolId),
                                INDEX idx_productId (productId),
                                INDEX idx_status (status),
                                INDEX idx_orderNo (orderNo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_general_ci COMMENT='兑换订单表';

