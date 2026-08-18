-- 企业考勤审批 SaaS — 初始化 SQL
-- 适用 MySQL 8；每张业务表均带 tenant_id 以支持多租户行级隔离（计划书 §2.5 / 代码计划 §2.1）

CREATE DATABASE IF NOT EXISTS attendance_saas DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE attendance_saas;

-- 租户（无 tenant_id 列，被多租户拦截器 ignoreTable 排除）
CREATE TABLE tenant (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    company_name  VARCHAR(128) NOT NULL,
    create_time   DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 员工 / 用户
CREATE TABLE sys_user (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id   BIGINT NOT NULL,
    dept_id     BIGINT NULL,
    name        VARCHAR(64) NOT NULL,
    phone       VARCHAR(20) NOT NULL,
    role        VARCHAR(20) NOT NULL COMMENT 'STAFF / LEAD / ADMIN',
    password    VARCHAR(100) NOT NULL COMMENT 'BCrypt',
    leader_id   BIGINT NULL,
    status      VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' COMMENT 'ACTIVE / DISABLED',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_tenant (tenant_id),
    INDEX idx_tenant_phone (tenant_id, phone)
);

-- 部门（支持多级 parent_id）
CREATE TABLE department (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id   BIGINT NOT NULL,
    name        VARCHAR(64) NOT NULL,
    parent_id   BIGINT NULL,
    leader_id   BIGINT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_tenant (tenant_id)
);

-- 考勤记录
CREATE TABLE attendance_record (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id   BIGINT NOT NULL,
    user_id     BIGINT NOT NULL,
    date        DATE NOT NULL,
    clock_in    DATETIME NULL,
    clock_out   DATETIME NULL,
    status      VARCHAR(20) NOT NULL DEFAULT 'NORMAL' COMMENT 'NORMAL / LATE / EARLY / ABSENT',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_tenant (tenant_id),
    INDEX idx_user_date (tenant_id, user_id, date)
);

-- 审批申请
CREATE TABLE approval_apply (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id     BIGINT NOT NULL,
    applicant_id  BIGINT NOT NULL,
    type          VARCHAR(20) NOT NULL COMMENT 'LEAVE / REIMBURSE',
    leave_type    VARCHAR(20) NULL,
    start_time    DATETIME NULL,
    end_time      DATETIME NULL,
    duration      DECIMAL(5,1) NULL,
    amount        DECIMAL(10,2) NULL,
    reason        VARCHAR(512) NULL,
    attachment    VARCHAR(512) NULL,
    status        VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING / APPROVED / REJECTED',
    approver_id   BIGINT NULL,
    create_time   DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_tenant (tenant_id),
    INDEX idx_applicant (tenant_id, applicant_id),
    INDEX idx_approver_status (tenant_id, approver_id, status)
);

-- 审批日志（留痕）
CREATE TABLE approval_log (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id    BIGINT NOT NULL,
    apply_id     BIGINT NOT NULL,
    approver_id  BIGINT NULL,
    action       VARCHAR(20) NOT NULL COMMENT 'SUBMIT / APPROVE / REJECT',
    remark       VARCHAR(512) NULL,
    time         DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_tenant (tenant_id),
    INDEX idx_apply (tenant_id, apply_id)
);
