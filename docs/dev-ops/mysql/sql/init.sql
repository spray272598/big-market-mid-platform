-- ============================================================
-- 营销中台 mid-platform 初始化脚本
-- 由 docker-entrypoint-initdb.d 在 MySQL 首次启动时自动执行
-- ============================================================

-- ============================================================
-- 1. 秒杀微服务 mid_platform_seckill
-- ============================================================
CREATE DATABASE IF NOT EXISTS mid_platform_seckill DEFAULT CHARSET utf8mb4;
USE mid_platform_seckill;

-- 秒杀活动
CREATE TABLE IF NOT EXISTS seckill_activity (
    activity_id    BIGINT       NOT NULL COMMENT '活动ID',
    activity_name  VARCHAR(128) NOT NULL COMMENT '活动名称',
    sku_id         BIGINT       NOT NULL COMMENT '商品SKU',
    product_id     BIGINT       NOT NULL COMMENT '商品ID',
    stock          INT          NOT NULL COMMENT '参与库存',
    buy_limit      INT          NOT NULL DEFAULT 0 COMMENT '每人限购数量',
    activity_price DECIMAL(10,2) NOT NULL COMMENT '秒杀活动价',
    status         INT          NOT NULL DEFAULT 0 COMMENT '0编辑 1已发布 2已关闭',
    start_time     DATETIME     NOT NULL COMMENT '开始时间',
    end_time       DATETIME     NOT NULL COMMENT '结束时间',
    create_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (activity_id),
    KEY idx_seckill_activity_sku (sku_id)
) ENGINE=InnoDB COMMENT='秒杀活动表';

-- 秒杀订单
CREATE TABLE IF NOT EXISTS seckill_order (
    order_id      VARCHAR(64)   NOT NULL COMMENT '秒杀单号',
    activity_id   BIGINT        NOT NULL COMMENT '活动ID',
    sku_id        BIGINT        NOT NULL COMMENT '商品SKU',
    product_id    BIGINT        NOT NULL COMMENT '商品ID',
    user_id       VARCHAR(64)   NOT NULL COMMENT '用户ID',
    quantity      INT           NOT NULL COMMENT '数量',
    price         DECIMAL(10,2) NOT NULL COMMENT '秒杀单价',
    total_amount  DECIMAL(10,2) NOT NULL COMMENT '总金额',
    order_status  INT           NOT NULL DEFAULT 0 COMMENT '0待支付 1已支付 2已关闭',
    create_time   DATETIME      NOT NULL COMMENT '创建时间',
    expire_time   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '超时时间',
    pay_time      DATETIME      DEFAULT NULL COMMENT '支付时间',
    PRIMARY KEY (order_id),
    KEY idx_seckill_order_user_activity (user_id, activity_id, order_status)
) ENGINE=InnoDB COMMENT='秒杀订单表';

-- ============================================================
-- 2. 拼团微服务 mid_platform_groupbuy
--    阶段①试算闭环：活动/折扣/SKU/渠道映射/人群标签明细
-- ============================================================
CREATE DATABASE IF NOT EXISTS mid_platform_groupbuy DEFAULT CHARSET utf8mb4;
USE mid_platform_groupbuy;

-- 拼团活动
CREATE TABLE IF NOT EXISTS group_buy_activity (
    id                BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '自增',
    activity_id       BIGINT       NOT NULL COMMENT '活动ID',
    activity_name     VARCHAR(128) NOT NULL COMMENT '活动名称',
    discount_id       VARCHAR(8)   NOT NULL COMMENT '折扣ID',
    group_type        TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '拼团方式（0自动成团、1达成目标拼团）',
    take_limit_count  INT          NOT NULL DEFAULT 1 COMMENT '拼团次数限制',
    target            INT          NOT NULL DEFAULT 1 COMMENT '拼团目标',
    valid_time        INT          NOT NULL DEFAULT 15 COMMENT '拼团时长（分钟）',
    status            TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '活动状态（0创建、1生效、2过期、3废弃）',
    start_time        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '活动开始时间',
    end_time          DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '活动结束时间',
    tag_id            VARCHAR(8)   DEFAULT NULL COMMENT '人群标签规则标识',
    tag_scope         VARCHAR(4)   DEFAULT NULL COMMENT '人群标签规则范围（1可见限制、2参与限制）',
    create_time       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uq_activity_id (activity_id)
) ENGINE=InnoDB COMMENT='拼团活动';

-- 折扣配置
CREATE TABLE IF NOT EXISTS group_buy_discount (
    id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '自增ID',
    discount_id     VARCHAR(8)   NOT NULL COMMENT '折扣ID',
    discount_name   VARCHAR(64)  NOT NULL COMMENT '折扣标题',
    discount_desc   VARCHAR(256) NOT NULL COMMENT '折扣描述',
    discount_type   TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '折扣类型（0:base、1:tag）',
    market_plan     VARCHAR(4)   NOT NULL DEFAULT 'ZJ' COMMENT '营销优惠计划（ZJ:直减、MJ:满减、N:N元购、ZK:折扣）',
    market_expr     VARCHAR(32)  NOT NULL COMMENT '营销优惠表达式',
    tag_id          VARCHAR(8)   DEFAULT NULL COMMENT '人群标签，特定优惠限定',
    create_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uq_discount_id (discount_id)
) ENGINE=InnoDB COMMENT='折扣配置';

-- 商品信息
CREATE TABLE IF NOT EXISTS sku (
    id              INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '自增ID',
    source          VARCHAR(8)    NOT NULL COMMENT '来源',
    channel         VARCHAR(8)    NOT NULL COMMENT '渠道',
    goods_id        VARCHAR(16)   NOT NULL COMMENT '商品ID',
    goods_name      VARCHAR(128)  NOT NULL COMMENT '商品名称',
    original_price  DECIMAL(10,2) NOT NULL COMMENT '商品价格',
    create_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uq_goods_id (goods_id)
) ENGINE=InnoDB COMMENT='商品信息';

-- 渠道商品活动配置关联表
CREATE TABLE IF NOT EXISTS sc_sku_activity (
    id          INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '自增ID',
    source      VARCHAR(8)  NOT NULL COMMENT '来源',
    channel     VARCHAR(8)  NOT NULL COMMENT '渠道',
    activity_id BIGINT      NOT NULL COMMENT '活动ID',
    goods_id    VARCHAR(16) NOT NULL COMMENT '商品ID',
    create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uq_sc_goodsid (source, channel, goods_id)
) ENGINE=InnoDB COMMENT='渠道商品活动配置关联表';

-- 人群标签明细（tag 优惠限定用）
CREATE TABLE IF NOT EXISTS crowd_tags_detail (
    id          INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '自增ID',
    tag_id      VARCHAR(32) NOT NULL COMMENT '人群ID',
    user_id     VARCHAR(64) NOT NULL COMMENT '用户ID',
    create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uq_tag_user (tag_id, user_id)
) ENGINE=InnoDB COMMENT='人群标签明细';

-- ---------- 试算闭环样例数据 ----------
INSERT INTO group_buy_activity (activity_id, activity_name, discount_id, group_type, take_limit_count, target, valid_time, status, start_time, end_time, tag_id, tag_scope)
VALUES (100123, '测试拼团活动', '25120207', 0, 1, 3, 15, 1, '2024-12-07 10:19:40', '2029-12-07 10:19:40', NULL, NULL);

INSERT INTO group_buy_discount (discount_id, discount_name, discount_desc, discount_type, market_plan, market_expr, tag_id)
VALUES ('25120207', '直减优惠', '满20元减20元', 0, 'ZJ', '20', NULL);

INSERT INTO sku (source, channel, goods_id, goods_name, original_price)
VALUES ('s01', 'c01', '9890001', '《手写MyBatis：渐进式源码实践》', 100.00);

INSERT INTO sc_sku_activity (source, channel, activity_id, goods_id)
VALUES ('s01', 'c01', 100123, '9890001');

-- ---------- 阶段②锁单+结算闭环 ----------
-- 拼团组队订单（开团/参团记录，承载目标量/完成量/锁单量）
CREATE TABLE IF NOT EXISTS group_buy_order (
    id               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '自增ID',
    team_id          VARCHAR(16)   NOT NULL COMMENT '拼单组队ID',
    activity_id      BIGINT        NOT NULL COMMENT '活动ID',
    source           VARCHAR(8)    NOT NULL COMMENT '渠道',
    channel          VARCHAR(8)    NOT NULL COMMENT '来源',
    original_price   DECIMAL(10,2) NOT NULL COMMENT '原始价格',
    deduction_price  DECIMAL(10,2) NOT NULL COMMENT '折扣金额',
    pay_price        DECIMAL(10,2) NOT NULL COMMENT '支付价格',
    target_count     INT           NOT NULL COMMENT '目标数量',
    complete_count   INT           NOT NULL DEFAULT 0 COMMENT '完成数量',
    lock_count       INT           NOT NULL DEFAULT 0 COMMENT '锁单数量',
    status           TINYINT(1)    NOT NULL DEFAULT 0 COMMENT '状态（0拼单中、1完成、2失败、3完成含退单）',
    valid_start_time DATETIME      NOT NULL COMMENT '拼团开始时间',
    valid_end_time   DATETIME      NOT NULL COMMENT '拼团结束时间',
    notify_type      TINYINT(1)    NOT NULL DEFAULT 0 COMMENT '回调类型（0 HTTP、1 MQ）',
    notify_url       VARCHAR(256)  DEFAULT NULL COMMENT '回调地址（HTTP 方式）',
    create_time      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uq_team_id (team_id)
) ENGINE=InnoDB COMMENT='拼团组队订单';

-- 拼团组队订单明细（每个用户每笔锁单一条，bizId 唯一索引兜底用户参与次数幂等）
CREATE TABLE IF NOT EXISTS group_buy_order_list (
    id               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '自增ID',
    user_id          VARCHAR(64)   NOT NULL COMMENT '用户ID',
    team_id          VARCHAR(16)   NOT NULL COMMENT '拼单组队ID',
    order_id         VARCHAR(16)   NOT NULL COMMENT '订单ID',
    activity_id      BIGINT        NOT NULL COMMENT '活动ID',
    start_time       DATETIME      DEFAULT NULL COMMENT '活动开始时间',
    end_time         DATETIME      DEFAULT NULL COMMENT '活动结束时间',
    goods_id         VARCHAR(16)   NOT NULL COMMENT '商品ID',
    source           VARCHAR(8)    NOT NULL COMMENT '渠道',
    channel          VARCHAR(8)    NOT NULL COMMENT '来源',
    original_price   DECIMAL(10,2) NOT NULL COMMENT '原始价格',
    deduction_price  DECIMAL(10,2) NOT NULL COMMENT '折扣金额',
    pay_price        DECIMAL(10,2) NOT NULL COMMENT '支付金额',
    status           TINYINT(1)    NOT NULL DEFAULT 0 COMMENT '状态（0初始锁定、1消费完成、2退单）',
    out_trade_no     VARCHAR(64)   NOT NULL COMMENT '外部交易单号',
    out_trade_time   DATETIME      DEFAULT NULL COMMENT '外部交易时间',
    biz_id           VARCHAR(128)  NOT NULL COMMENT '唯一业务ID（活动ID_用户ID_参与次数）',
    create_time      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uq_out_trade_no_user (out_trade_no, user_id),
    UNIQUE KEY uq_biz_id (biz_id),
    KEY idx_team_id (team_id)
) ENGINE=InnoDB COMMENT='拼团组队订单明细';

-- 回调任务（拼团完成时写入，由定时任务/异步线程消费执行回调通知）
CREATE TABLE IF NOT EXISTS notify_task (
    id               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '自增ID',
    activity_id      BIGINT        NOT NULL COMMENT '活动ID',
    team_id          VARCHAR(16)   NOT NULL COMMENT '拼单组队ID',
    notify_category  VARCHAR(32)   NOT NULL COMMENT '回调种类',
    notify_type      TINYINT(1)    NOT NULL DEFAULT 0 COMMENT '回调类型（0 HTTP、1 MQ）',
    notify_mq        VARCHAR(128)  DEFAULT NULL COMMENT '回调消息（MQ 方式）',
    notify_url       VARCHAR(256)  DEFAULT NULL COMMENT '回调地址（HTTP 方式）',
    notify_count     INT           NOT NULL DEFAULT 0 COMMENT '回调次数',
    notify_status    TINYINT(1)    NOT NULL DEFAULT 0 COMMENT '回调状态（0初始、1完成、2重试、3失败）',
    parameter_json   TEXT          DEFAULT NULL COMMENT '参数对象JSON',
    uuid             VARCHAR(128)  NOT NULL COMMENT '唯一标识',
    create_time      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uq_uuid (uuid),
    KEY idx_team_id (team_id),
    KEY idx_notify_status (notify_status)
) ENGINE=InnoDB COMMENT='回调任务';

-- ============================================================
-- 3. 抽奖微服务 mid_platform_lottery
--    表结构随 lottery-market 领域实现补齐
-- ============================================================
CREATE DATABASE IF NOT EXISTS mid_platform_lottery DEFAULT CHARSET utf8mb4;
