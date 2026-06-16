-- 江西联通校园青创社渠道管理系统 数据库表结构
-- 注意：需先手动创建数据库 CREATE DATABASE campus_db DEFAULT CHARACTER SET utf8mb4;

-- 1. 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    username    VARCHAR(64)  NOT NULL COMMENT '登录账号',
    password    VARCHAR(128) NOT NULL COMMENT '密码(BCrypt)',
    real_name   VARCHAR(64)  DEFAULT NULL COMMENT '真实姓名',
    phone       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    role        VARCHAR(32)  NOT NULL COMMENT '角色:PROVINCE_ADMIN,CITY_ADMIN,CAMPUS_MANAGER,PRESIDENT,CAPTAIN,MEMBER',
    parent_id   BIGINT       DEFAULT NULL COMMENT '上级用户ID',
    campus_id   BIGINT       DEFAULT NULL COMMENT '所属校园ID',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态:0禁用1启用',
    create_time DATETIME     DEFAULT NULL COMMENT '创建时间',
    update_time DATETIME     DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username),
    KEY idx_parent (parent_id),
    KEY idx_campus (campus_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 2. 校园表
CREATE TABLE IF NOT EXISTS campus (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    name        VARCHAR(128) NOT NULL COMMENT '校园名称',
    city        VARCHAR(64)  DEFAULT NULL COMMENT '所在城市',
    address     VARCHAR(255) DEFAULT NULL COMMENT '地址',
    manager_id  BIGINT       DEFAULT NULL COMMENT '校园经理ID',
    create_time DATETIME     DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='校园表';

-- 3. 佣金配置表
CREATE TABLE IF NOT EXISTS commission_config (
    id              BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    business_type   VARCHAR(32)   NOT NULL COMMENT '业务类型:MOBILE,BROADBAND,SECONDARY',
    base_amount     DECIMAL(10,2) NOT NULL COMMENT '基础佣金',
    president_ratio DECIMAL(5,4)  NOT NULL COMMENT '社长分成比例',
    captain_ratio   DECIMAL(5,4)  NOT NULL COMMENT '队长分成比例',
    member_ratio    DECIMAL(5,4)  NOT NULL COMMENT '队员分成比例',
    create_time     DATETIME      DEFAULT NULL COMMENT '创建时间',
    update_time     DATETIME      DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_business_type (business_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='佣金配置表';

-- 4. 业务发展记录表
CREATE TABLE IF NOT EXISTS business_record (
    id               BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    submitter_id     BIGINT       NOT NULL COMMENT '提交人ID',
    business_type    VARCHAR(32)  NOT NULL COMMENT '业务类型:MOBILE,BROADBAND,SECONDARY',
    customer_name    VARCHAR(64)  DEFAULT NULL COMMENT '客户姓名',
    customer_phone   VARCHAR(20)  DEFAULT NULL COMMENT '客户手机号',
    customer_id_card VARCHAR(32)  DEFAULT NULL COMMENT '客户身份证',
    status           VARCHAR(16)  NOT NULL DEFAULT 'PENDING' COMMENT '状态:PENDING,APPROVED,REJECTED',
    reject_reason    VARCHAR(255) DEFAULT NULL COMMENT '拒绝原因',
    reviewer_id      BIGINT       DEFAULT NULL COMMENT '审核人ID',
    review_time      DATETIME     DEFAULT NULL COMMENT '审核时间',
    remark           VARCHAR(255) DEFAULT NULL COMMENT '备注',
    create_time      DATETIME     DEFAULT NULL COMMENT '创建时间',
    update_time      DATETIME     DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_submitter (submitter_id),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='业务发展记录表';

-- 5. 佣金结算表
CREATE TABLE IF NOT EXISTS commission_record (
    id                  BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    business_record_id  BIGINT        NOT NULL COMMENT '业务记录ID',
    user_id             BIGINT        NOT NULL COMMENT '获得佣金的用户ID',
    role_type           VARCHAR(16)   NOT NULL COMMENT '角色:MEMBER,CAPTAIN,PRESIDENT',
    amount              DECIMAL(10,2) NOT NULL COMMENT '佣金金额',
    status              VARCHAR(16)   NOT NULL DEFAULT 'PENDING' COMMENT '状态:PENDING,SETTLED',
    create_time         DATETIME      DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_business_record (business_record_id),
    KEY idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='佣金结算表';

-- 6. 操作日志表
CREATE TABLE IF NOT EXISTS sys_log (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id     BIGINT       DEFAULT NULL COMMENT '操作用户ID',
    username    VARCHAR(64)  DEFAULT NULL COMMENT '操作用户名',
    action      VARCHAR(64)  DEFAULT NULL COMMENT '操作动作',
    detail      VARCHAR(512) DEFAULT NULL COMMENT '详情',
    ip          VARCHAR(64)  DEFAULT NULL COMMENT 'IP地址',
    create_time DATETIME     DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';
