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
--    表结构随 group-buy-market 领域实现补齐
-- ============================================================
CREATE DATABASE IF NOT EXISTS mid_platform_groupbuy DEFAULT CHARSET utf8mb4;

-- ============================================================
-- 3. 抽奖微服务 mid_platform_lottery
--    表结构随 lottery-market 领域实现补齐
-- ============================================================
CREATE DATABASE IF NOT EXISTS mid_platform_lottery DEFAULT CHARSET utf8mb4;
