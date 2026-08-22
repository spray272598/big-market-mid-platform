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
-- ============================================================
CREATE DATABASE IF NOT EXISTS mid_platform_lottery DEFAULT CHARSET utf8mb4;
USE mid_platform_lottery;

-- 抽奖活动
CREATE TABLE IF NOT EXISTS raffle_activity (
    id                BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '自增ID',
    activity_id       BIGINT       NOT NULL COMMENT '活动ID',
    activity_name     VARCHAR(128) NOT NULL COMMENT '活动名称',
    activity_desc     VARCHAR(256) NOT NULL COMMENT '活动描述',
    strategy_id       BIGINT       NOT NULL COMMENT '抽奖策略ID',
    take_limit_count  INT          NOT NULL DEFAULT 1 COMMENT '参与次数限制',
    state             TINYINT      NOT NULL DEFAULT 0 COMMENT '状态：0创建、1激活、2关闭',
    start_time        DATETIME     NOT NULL COMMENT '开始时间',
    end_time          DATETIME     NOT NULL COMMENT '结束时间',
    create_time       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uq_activity_id (activity_id)
) ENGINE=InnoDB COMMENT='抽奖活动表';

-- 抽奖活动计数
CREATE TABLE IF NOT EXISTS raffle_activity_count (
    id               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '自增ID',
    activity_id      BIGINT NOT NULL COMMENT '活动ID',
    total_count      INT    NOT NULL COMMENT '总次数',
    total_surplus_count INT NOT NULL COMMENT '总剩余次数',
    day_count        INT    NOT NULL COMMENT '日次数',
    day_surplus_count INT    NOT NULL COMMENT '日剩余次数',
    month_count      INT    NOT NULL COMMENT '月次数',
    month_surplus_count INT  NOT NULL COMMENT '月剩余次数',
    create_time      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uq_activity_id (activity_id)
) ENGINE=InnoDB COMMENT='抽奖活动计数表';

-- 抽奖活动SKU
CREATE TABLE IF NOT EXISTS raffle_activity_sku (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '自增ID',
    activity_id BIGINT NOT NULL COMMENT '活动ID',
    sku         BIGINT NOT NULL COMMENT 'SKU',
    sku_count   INT    NOT NULL COMMENT 'SKU库存',
    product_id  VARCHAR(32)  DEFAULT NULL COMMENT '商品ID',
    product_name VARCHAR(128) DEFAULT NULL COMMENT '商品名称',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uq_sku (sku)
) ENGINE=InnoDB COMMENT='抽奖活动SKU表';

-- 抽奖活动Stage（渠道映射）
CREATE TABLE IF NOT EXISTS raffle_activity_stage (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '自增ID',
    channel     VARCHAR(8)   NOT NULL COMMENT '渠道',
    source      VARCHAR(8)   NOT NULL COMMENT '来源',
    activity_id BIGINT       NOT NULL COMMENT '活动ID',
    state       TINYINT      NOT NULL DEFAULT 0 COMMENT '状态',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id)
) ENGINE=InnoDB COMMENT='抽奖活动Stage表';

-- 抽奖活动账户
CREATE TABLE IF NOT EXISTS raffle_activity_account (
    id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '自增ID',
    activity_id  BIGINT       NOT NULL COMMENT '活动ID',
    user_id      VARCHAR(64)  NOT NULL COMMENT '用户ID',
    total_count  INT          NOT NULL COMMENT '总次数',
    total_quota  INT          NOT NULL COMMENT '总配额',
    month_count  INT          NOT NULL COMMENT '月次数',
    month_quota  INT          NOT NULL COMMENT '月配额',
    day_count    INT          NOT NULL COMMENT '日次数',
    day_quota    INT          NOT NULL COMMENT '日配额',
    create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uq_user_activity (user_id, activity_id)
) ENGINE=InnoDB COMMENT='抽奖活动账户表';

-- 抽奖活动账户日
CREATE TABLE IF NOT EXISTS raffle_activity_account_day (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '自增ID',
    activity_id BIGINT      NOT NULL COMMENT '活动ID',
    user_id     VARCHAR(64) NOT NULL COMMENT '用户ID',
    day         VARCHAR(10) NOT NULL COMMENT '日期',
    day_count   INT         NOT NULL COMMENT '日次数',
    day_quota   INT         NOT NULL COMMENT '日配额',
    create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uq_user_activity_day (user_id, activity_id, day)
) ENGINE=InnoDB COMMENT='抽奖活动账户日表';

-- 抽奖活动账户月
CREATE TABLE IF NOT EXISTS raffle_activity_account_month (
    id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '自增ID',
    activity_id  BIGINT      NOT NULL COMMENT '活动ID',
    user_id      VARCHAR(64) NOT NULL COMMENT '用户ID',
    month        VARCHAR(7)  NOT NULL COMMENT '月份',
    month_count  INT         NOT NULL COMMENT '月次数',
    month_quota  INT         NOT NULL COMMENT '月配额',
    create_time  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uq_user_activity_month (user_id, activity_id, month)
) ENGINE=InnoDB COMMENT='抽奖活动账户月表';

-- 抽奖活动订单
CREATE TABLE IF NOT EXISTS raffle_activity_order (
    id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '自增ID',
    user_id      VARCHAR(64)  NOT NULL COMMENT '用户ID',
    activity_id  BIGINT       NOT NULL COMMENT '活动ID',
    strategy_id  BIGINT       NOT NULL COMMENT '策略ID',
    order_id     VARCHAR(16)  NOT NULL COMMENT '订单ID',
    order_time   DATETIME     NOT NULL COMMENT '下单时间',
    state        TINYINT      NOT NULL DEFAULT 0 COMMENT '状态：0创建、1已使用、2已取消',
    end_date_time DATETIME    NOT NULL COMMENT '活动结束时间',
    create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uq_order_id (order_id)
) ENGINE=InnoDB COMMENT='抽奖活动订单表';

-- 策略
CREATE TABLE IF NOT EXISTS strategy (
    id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '自增ID',
    strategy_id   BIGINT       NOT NULL COMMENT '策略ID',
    strategy_name VARCHAR(128) NOT NULL COMMENT '策略名称',
    strategy_desc VARCHAR(256) NOT NULL COMMENT '策略描述',
    state         TINYINT      NOT NULL DEFAULT 0 COMMENT '状态',
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uq_strategy_id (strategy_id)
) ENGINE=InnoDB COMMENT='抽奖策略表';

-- 策略奖品
CREATE TABLE IF NOT EXISTS strategy_award (
    id               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '自增ID',
    strategy_id      BIGINT        NOT NULL COMMENT '策略ID',
    award_id         INT           NOT NULL COMMENT '奖品ID',
    award_title      VARCHAR(128)  NOT NULL COMMENT '奖品标题',
    award_subtitle   VARCHAR(256)  DEFAULT NULL COMMENT '奖品副标题',
    award_rate       DECIMAL(6,4)  NOT NULL COMMENT '中奖概率',
    award_count      INT           NOT NULL DEFAULT 0 COMMENT '奖品数量',
    award_surplus_count INT        NOT NULL DEFAULT 0 COMMENT '奖品剩余数量',
    sort             INT           NOT NULL DEFAULT 0 COMMENT '排序',
    state            TINYINT       NOT NULL DEFAULT 0 COMMENT '状态',
    rule_models      VARCHAR(256)  DEFAULT NULL COMMENT '规则模型',
    create_time      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_strategy_award (strategy_id, award_id)
) ENGINE=InnoDB COMMENT='策略奖品表';

-- 策略规则
CREATE TABLE IF NOT EXISTS strategy_rule (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '自增ID',
    strategy_id BIGINT      NOT NULL COMMENT '策略ID',
    award_id    INT         DEFAULT NULL COMMENT '奖品ID',
    rule_type   TINYINT     NOT NULL DEFAULT 0 COMMENT '规则类型',
    rule_model  VARCHAR(32) NOT NULL COMMENT '规则模型',
    rule_value  VARCHAR(256) NOT NULL COMMENT '规则值',
    rule_desc   VARCHAR(128) NOT NULL COMMENT '规则描述',
    state       TINYINT     NOT NULL DEFAULT 0 COMMENT '状态',
    create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uq_strategy_rule (strategy_id, rule_model)
) ENGINE=InnoDB COMMENT='策略规则表';

-- 规则树
CREATE TABLE IF NOT EXISTS rule_tree (
    id                BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '自增ID',
    tree_id           VARCHAR(32)  NOT NULL COMMENT '树ID',
    tree_name         VARCHAR(64)  NOT NULL COMMENT '树名称',
    tree_root_node_id VARCHAR(32)  DEFAULT NULL COMMENT '树根节点ID',
    state             TINYINT      NOT NULL DEFAULT 0 COMMENT '状态',
    create_time       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uq_tree_id (tree_id)
) ENGINE=InnoDB COMMENT='规则树表';

-- 规则树节点
CREATE TABLE IF NOT EXISTS rule_tree_node (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '自增ID',
    tree_id     VARCHAR(32)  NOT NULL COMMENT '树ID',
    rule_id     VARCHAR(32)  NOT NULL COMMENT '规则ID',
    rule_type   VARCHAR(32)  NOT NULL COMMENT '规则类型',
    rule_value  VARCHAR(256) DEFAULT NULL COMMENT '规则值',
    node_type   VARCHAR(32)  DEFAULT NULL COMMENT '节点类型',
    state       TINYINT      NOT NULL DEFAULT 0 COMMENT '状态',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id)
) ENGINE=InnoDB COMMENT='规则树节点表';

-- 规则树节点连线
CREATE TABLE IF NOT EXISTS rule_tree_node_line (
    id               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '自增ID',
    tree_id          VARCHAR(32)  NOT NULL COMMENT '树ID',
    rule_node_from   VARCHAR(32)  NOT NULL COMMENT '起始节点',
    rule_node_to     VARCHAR(32)  NOT NULL COMMENT '目标节点',
    rule_limit_type  VARCHAR(32)  NOT NULL COMMENT '规则限制类型',
    rule_limit_value VARCHAR(32)  NOT NULL COMMENT '规则限制值',
    state            TINYINT      NOT NULL DEFAULT 0 COMMENT '状态',
    create_time      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id)
) ENGINE=InnoDB COMMENT='规则树节点连线表';

-- 用户积分账户
CREATE TABLE IF NOT EXISTS user_credit_account (
    id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '自增ID',
    user_id         VARCHAR(64) NOT NULL COMMENT '用户ID',
    total_amount    INT         NOT NULL DEFAULT 0 COMMENT '总积分',
    available_amount INT        NOT NULL DEFAULT 0 COMMENT '可用积分',
    frozen_amount   INT         NOT NULL DEFAULT 0 COMMENT '冻结积分',
    create_time     DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uq_user_id (user_id)
) ENGINE=InnoDB COMMENT='用户积分账户表';

-- 用户积分订单
CREATE TABLE IF NOT EXISTS user_credit_order (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '自增ID',
    user_id     VARCHAR(64)  NOT NULL COMMENT '用户ID',
    order_id    VARCHAR(16)  NOT NULL COMMENT '订单ID',
    trade_type  VARCHAR(32)  NOT NULL COMMENT '交易类型',
    trade_name  VARCHAR(32)  NOT NULL COMMENT '交易名称',
    amount      INT          NOT NULL COMMENT '金额',
    state       TINYINT      NOT NULL DEFAULT 0 COMMENT '状态',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uq_order_id (order_id)
) ENGINE=InnoDB COMMENT='用户积分订单表';

-- 用户奖品记录
CREATE TABLE IF NOT EXISTS user_award_record (
    id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '自增ID',
    user_id      VARCHAR(64)  NOT NULL COMMENT '用户ID',
    strategy_id  BIGINT       NOT NULL COMMENT '策略ID',
    award_id     INT          NOT NULL COMMENT '奖品ID',
    award_title  VARCHAR(128) NOT NULL COMMENT '奖品标题',
    order_id     VARCHAR(16)  NOT NULL COMMENT '订单ID',
    award_time   DATETIME     NOT NULL COMMENT '发奖时间',
    state        TINYINT      NOT NULL DEFAULT 0 COMMENT '状态',
    create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uq_order_id (order_id)
) ENGINE=InnoDB COMMENT='用户奖品记录表';

-- 任务表
CREATE TABLE IF NOT EXISTS task (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '自增ID',
    user_id     VARCHAR(64)  NOT NULL COMMENT '用户ID',
    topic_id    VARCHAR(64)  DEFAULT NULL COMMENT '主题ID',
    message_id  VARCHAR(64)  DEFAULT NULL COMMENT '消息ID',
    state       TINYINT      NOT NULL DEFAULT 0 COMMENT '状态',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id)
) ENGINE=InnoDB COMMENT='任务表';
