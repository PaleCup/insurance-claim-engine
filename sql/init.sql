-- 1. 新建数据库
CREATE DATABASE IF NOT EXISTS `insurance_claim_db`
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_general_ci;

USE `insurance_claim_db`;

-- 2. 客户表（基础主数据与唯一约束）
CREATE TABLE IF NOT EXISTS `customer` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `name`        VARCHAR(64)  NOT NULL COMMENT '客户姓名',
    `phone`       VARCHAR(20)  NOT NULL COMMENT '手机号（唯一）',
    `id_card`     VARCHAR(32)  NOT NULL COMMENT '身份证号（唯一）',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_phone` (`phone`),
    UNIQUE KEY `uk_id_card` (`id_card`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客户主数据表';

-- 3. 保单表
CREATE TABLE IF NOT EXISTS `policy` (
    `id`              BIGINT         NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `policy_no`       VARCHAR(64)    NOT NULL COMMENT '保单号',
    `customer_id`     BIGINT         NOT NULL COMMENT '客户ID',
    `insurance_type`  VARCHAR(32)    NOT NULL COMMENT '险种：MEDICAL / ACCIDENT / CRITICAL',
    `coverage_amount` DECIMAL(12, 2) NOT NULL COMMENT '保额上限',
    `deductible`      DECIMAL(12, 2) NOT NULL DEFAULT 0.00 COMMENT '免赔额',
    `status`          VARCHAR(32)    NOT NULL DEFAULT 'ACTIVE' COMMENT '状态：ACTIVE / EXPIRED / CANCELLED',
    `create_time`     DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`     DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_policy_no` (`policy_no`),
    KEY `idx_customer_id` (`customer_id`),
    KEY `idx_type_status` (`insurance_type`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='保单表';

-- 4. 理赔单表（claim_no 幂等防重 + status 状态机 + version 乐观锁）
CREATE TABLE IF NOT EXISTS `claim_order` (
    `id`              BIGINT         NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `claim_no`        VARCHAR(64)    NOT NULL COMMENT '理赔单号',
    `policy_id`       BIGINT         NOT NULL COMMENT '关联保单ID',
    `customer_id`     BIGINT         NOT NULL COMMENT '客户ID',
    `insurance_type`  VARCHAR(32)    NOT NULL COMMENT '险种快照',
    `claim_amount`    DECIMAL(12, 2) NOT NULL COMMENT '申请理赔金额',
    `approved_amount` DECIMAL(12, 2) NOT NULL DEFAULT 0.00 COMMENT '策略引擎核定赔付金额',
    `status`          VARCHAR(32)    NOT NULL COMMENT '状态机：DRAFT / PENDING_AUDIT / APPROVED / PAID / REJECTED',
    `remark`          VARCHAR(255)   DEFAULT NULL COMMENT '出险说明或审核备注',
    `version`         INT            NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
    `create_time`     DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`     DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_claim_no` (`claim_no`),
    KEY `idx_policy_id` (`policy_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='理赔单表';

-- 5. 打款流水表（用于日终定时任务与 claim_order 对账）
CREATE TABLE IF NOT EXISTS `payout_record` (
    `id`            BIGINT         NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `payout_no`     VARCHAR(64)    NOT NULL COMMENT '打款流水号（唯一）',
    `claim_no`      VARCHAR(64)    NOT NULL COMMENT '关联理赔单号',
    `amount`        DECIMAL(12, 2) NOT NULL COMMENT '打款金额（元）',
    `payout_status` VARCHAR(32)    NOT NULL DEFAULT 'INIT' COMMENT '打款状态：INIT-初始化, SUCCESS-打款成功, FAILED-打款失败',
    `payout_time`   DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '打款时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_payout_no` (`payout_no`),
    KEY `idx_claim_no` (`claim_no`),
    KEY `idx_payout_time` (`payout_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='打款流水表';
