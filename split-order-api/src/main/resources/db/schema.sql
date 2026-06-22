-- ============================================================
-- 医美集团咨询师业绩拆单系统数据库Schema
-- 版本: 1.0.0
-- 数据库: MySQL 8.0+
-- ============================================================

CREATE DATABASE IF NOT EXISTS split_order DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE split_order;

-- ============================================================
-- 基础信息表
-- ============================================================

-- 1. 门店表
CREATE TABLE IF NOT EXISTS t_store (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    store_code VARCHAR(32) NOT NULL UNIQUE COMMENT '门店编码',
    store_name VARCHAR(128) NOT NULL COMMENT '门店名称',
    brand_code VARCHAR(32) NOT NULL COMMENT '品牌编码',
    brand_name VARCHAR(128) NOT NULL COMMENT '品牌名称',
    region_code VARCHAR(32) COMMENT '区域编码',
    region_name VARCHAR(64) COMMENT '区域名称',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态:1-启用,0-停用',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_brand_code (brand_code),
    INDEX idx_store_code (store_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='门店表';

-- 2. 咨询师表
CREATE TABLE IF NOT EXISTS t_consultant (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    consultant_code VARCHAR(32) NOT NULL UNIQUE COMMENT '咨询师编码',
    consultant_name VARCHAR(64) NOT NULL COMMENT '咨询师姓名',
    consultant_type TINYINT NOT NULL COMMENT '咨询师类型:1-首咨,2-网电,3-现场,4-医生,5-运营',
    store_code VARCHAR(32) NOT NULL COMMENT '所属门店编码',
    store_name VARCHAR(128) NOT NULL COMMENT '所属门店名称',
    dept_code VARCHAR(32) COMMENT '部门编码',
    dept_name VARCHAR(64) COMMENT '部门名称',
    phone VARCHAR(20) COMMENT '联系电话',
    employee_no VARCHAR(32) COMMENT '工号',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态:1-在职,0-离职',
    entry_date DATE COMMENT '入职日期',
    leave_date DATE COMMENT '离职日期',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_store_code (store_code),
    INDEX idx_consultant_type (consultant_type),
    INDEX idx_consultant_code (consultant_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='咨询师表';

-- 3. 顾客表
CREATE TABLE IF NOT EXISTS t_customer (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    customer_code VARCHAR(32) NOT NULL UNIQUE COMMENT '顾客编码',
    customer_name VARCHAR(64) COMMENT '顾客姓名',
    phone VARCHAR(20) COMMENT '手机号',
    id_card_no VARCHAR(32) COMMENT '身份证号(加密)',
    gender TINYINT COMMENT '性别:1-男,2-女',
    birthday DATE COMMENT '生日',
    customer_source TINYINT COMMENT '顾客来源:1-自然到店,2-网电咨询,3-转介绍,4-活动邀约,5-其他',
    source_channel VARCHAR(64) COMMENT '来源渠道明细',
    first_consultant_code VARCHAR(32) COMMENT '首咨咨询师编码',
    first_consult_time DATETIME COMMENT '首咨时间',
    first_deal_store_code VARCHAR(32) COMMENT '首单门店编码',
    first_deal_time DATETIME COMMENT '首单时间',
    member_level VARCHAR(32) COMMENT '会员等级',
    total_consume_amount DECIMAL(18,2) DEFAULT 0 COMMENT '累计消费金额',
    total_deal_count INT DEFAULT 0 COMMENT '累计成交次数',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态:1-正常,0-无效',
    remark VARCHAR(512) COMMENT '备注',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_phone (phone),
    INDEX idx_customer_code (customer_code),
    INDEX idx_first_consultant (first_consultant_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='顾客表';

-- 4. 顾客归属关系表
CREATE TABLE IF NOT EXISTS t_customer_ownership (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    customer_code VARCHAR(32) NOT NULL COMMENT '顾客编码',
    ownership_type TINYINT NOT NULL COMMENT '归属类型:1-首咨,2-网电,3-现场,4-医生,5-复购',
    consultant_code VARCHAR(32) NOT NULL COMMENT '咨询师编码',
    consultant_name VARCHAR(64) NOT NULL COMMENT '咨询师姓名',
    store_code VARCHAR(32) NOT NULL COMMENT '门店编码',
    effective_start_time DATETIME NOT NULL COMMENT '生效开始时间',
    effective_end_time DATETIME COMMENT '生效结束时间(NULL表示长期有效)',
    is_current TINYINT NOT NULL DEFAULT 1 COMMENT '是否当前有效:1-是,0-否',
    priority INT DEFAULT 0 COMMENT '优先级(数字越大优先级越高)',
    related_order_code VARCHAR(32) COMMENT '关联订单号',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_customer_ownership (customer_code, ownership_type, consultant_code, effective_start_time),
    INDEX idx_customer_code (customer_code),
    INDEX idx_consultant_code (consultant_code),
    INDEX idx_effective_time (effective_start_time, effective_end_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='顾客归属关系表';

-- 5. 品项表
CREATE TABLE IF NOT EXISTS t_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    item_code VARCHAR(32) NOT NULL UNIQUE COMMENT '品项编码',
    item_name VARCHAR(256) NOT NULL COMMENT '品项名称',
    item_category VARCHAR(64) COMMENT '品项分类',
    item_type VARCHAR(32) COMMENT '品项类型:CONSULT-咨询类,SURGERY-手术类,INJECT-注射类,SKIN-皮肤类,OTHER-其他',
    brand_code VARCHAR(32) NOT NULL COMMENT '品牌编码',
    original_price DECIMAL(18,2) COMMENT '原价',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态:1-启用,0-停用',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_brand_code (brand_code),
    INDEX idx_item_type (item_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='品项表';

-- ============================================================
-- 交易订单表
-- ============================================================

-- 6. 订单主表
CREATE TABLE IF NOT EXISTS t_order (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    order_code VARCHAR(32) NOT NULL UNIQUE COMMENT '订单号',
    original_order_code VARCHAR(32) COMMENT '原始订单号(退单/改单时关联)',
    order_type TINYINT NOT NULL COMMENT '订单类型:1-正常单,2-退单,3-改单,4-补款',
    order_status TINYINT NOT NULL COMMENT '订单状态:1-待付款,2-已付款,3-已完成,4-已退单,5-已取消',
    brand_code VARCHAR(32) NOT NULL COMMENT '品牌编码',
    brand_name VARCHAR(128) NOT NULL COMMENT '品牌名称',
    store_code VARCHAR(32) NOT NULL COMMENT '成交门店编码',
    store_name VARCHAR(128) NOT NULL COMMENT '成交门店名称',
    customer_code VARCHAR(32) NOT NULL COMMENT '顾客编码',
    customer_name VARCHAR(64) COMMENT '顾客姓名',
    customer_phone VARCHAR(20) COMMENT '顾客手机号',
    deal_time DATETIME NOT NULL COMMENT '成交时间',
    total_amount DECIMAL(18,2) NOT NULL DEFAULT 0 COMMENT '订单总金额',
    discount_amount DECIMAL(18,2) DEFAULT 0 COMMENT '优惠金额',
    actual_amount DECIMAL(18,2) NOT NULL DEFAULT 0 COMMENT '实付金额',
    payment_method VARCHAR(32) COMMENT '支付方式',
    pay_time DATETIME COMMENT '支付时间',
    customer_source TINYINT COMMENT '顾客来源(订单快照)',
    source_channel VARCHAR(64) COMMENT '来源渠道(订单快照)',
    is_first_deal TINYINT DEFAULT 0 COMMENT '是否首单:1-是,0-否',
    is_cross_store TINYINT DEFAULT 0 COMMENT '是否跨店:1-是,0-否',
    split_batch_no VARCHAR(64) COMMENT '拆单批次号',
    split_status TINYINT NOT NULL DEFAULT 0 COMMENT '拆单状态:0-待拆单,1-拆单中,2-拆单完成,3-待人工处理,4-拆单失败',
    sync_finance_status TINYINT DEFAULT 0 COMMENT '同步财务状态:0-待同步,1-同步中,2-已同步,3-同步失败',
    sync_finance_time DATETIME COMMENT '同步财务时间',
    refund_time DATETIME COMMENT '退单时间',
    remark VARCHAR(1024) COMMENT '备注',
    cashier_code VARCHAR(32) COMMENT '收银员编码',
    cashier_name VARCHAR(64) COMMENT '收银员姓名',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_order_code (order_code),
    INDEX idx_customer_code (customer_code),
    INDEX idx_store_deal_time (store_code, deal_time),
    INDEX idx_split_status (split_status),
    INDEX idx_split_batch_no (split_batch_no),
    INDEX idx_original_order_code (original_order_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单主表';

-- 7. 订单品项明细表
CREATE TABLE IF NOT EXISTS t_order_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    order_code VARCHAR(32) NOT NULL COMMENT '订单号',
    item_code VARCHAR(32) NOT NULL COMMENT '品项编码',
    item_name VARCHAR(256) NOT NULL COMMENT '品项名称',
    item_category VARCHAR(64) COMMENT '品项分类',
    item_type VARCHAR(32) COMMENT '品项类型',
    quantity INT NOT NULL DEFAULT 1 COMMENT '数量',
    unit_price DECIMAL(18,2) NOT NULL COMMENT '单价',
    original_amount DECIMAL(18,2) NOT NULL COMMENT '原价金额',
    discount_amount DECIMAL(18,2) DEFAULT 0 COMMENT '优惠金额',
    actual_amount DECIMAL(18,2) NOT NULL COMMENT '实付金额',
    card_deduct_amount DECIMAL(18,2) DEFAULT 0 COMMENT '卡扣金额',
    perform_doctor_code VARCHAR(32) COMMENT '执行医生编码',
    perform_doctor_name VARCHAR(64) COMMENT '执行医生姓名',
    appoint_time DATETIME COMMENT '预约时间',
    perform_status TINYINT DEFAULT 0 COMMENT '执行状态:0-待执行,1-已执行,2-部分执行,3-已取消',
    remark VARCHAR(512) COMMENT '备注',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_order_code (order_code),
    INDEX idx_item_code (item_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单品项明细表';

-- 8. 订单角色关联表 (订单中各参与角色信息)
CREATE TABLE IF NOT EXISTS t_order_role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    order_code VARCHAR(32) NOT NULL COMMENT '订单号',
    role_type TINYINT NOT NULL COMMENT '角色类型:1-首咨,2-网电邀约,3-现场面诊,4-医生转化,5-执行医生,6-其他',
    consultant_code VARCHAR(32) NOT NULL COMMENT '咨询师编码',
    consultant_name VARCHAR(64) NOT NULL COMMENT '咨询师姓名',
    store_code VARCHAR(32) NOT NULL COMMENT '咨询师所属门店编码',
    store_name VARCHAR(128) COMMENT '咨询师所属门店名称',
    involvement_degree INT DEFAULT 100 COMMENT '参与度(百分比)',
    role_source TINYINT COMMENT '角色来源:1-系统自动识别,2-订单录入,3-人工调整',
    remark VARCHAR(512) COMMENT '备注',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_order_role (order_code, role_type, consultant_code),
    INDEX idx_order_code (order_code),
    INDEX idx_consultant_code (consultant_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单角色关联表';

-- ============================================================
-- 拆单规则配置表
-- ============================================================

-- 9. 拆单规则主表
CREATE TABLE IF NOT EXISTS t_split_rule (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    rule_code VARCHAR(64) NOT NULL UNIQUE COMMENT '规则编码',
    rule_name VARCHAR(128) NOT NULL COMMENT '规则名称',
    rule_type VARCHAR(32) NOT NULL COMMENT '规则类型:FIRST_CONSULT-首咨保护,NETWORK_INVITE-网电邀约,ONSITE_CONSULT-现场面诊,DOCTOR_CONVERT-医生转化,CROSS_STORE-跨店复购,CUSTOM-自定义',
    rule_priority INT NOT NULL DEFAULT 0 COMMENT '规则优先级(数字越大越优先)',
    brand_code VARCHAR(32) NOT NULL COMMENT '适用品牌编码',
    brand_name VARCHAR(128) NOT NULL COMMENT '适用品牌名称',
    applicable_stores TEXT COMMENT '适用门店编码列表(逗号分隔,空表示所有门店)',
    applicable_item_types TEXT COMMENT '适用品项类型(逗号分隔,空表示所有类型)',
    effective_start_time DATETIME NOT NULL COMMENT '生效开始时间',
    effective_end_time DATETIME COMMENT '生效结束时间(NULL表示长期有效)',
    rule_status TINYINT NOT NULL DEFAULT 1 COMMENT '规则状态:0-停用,1-启用',
    rule_config JSON NOT NULL COMMENT '规则配置JSON',
    description VARCHAR(1024) COMMENT '规则描述',
    version INT NOT NULL DEFAULT 1 COMMENT '版本号',
    version_remark VARCHAR(512) COMMENT '版本变更说明',
    create_by VARCHAR(64) NOT NULL COMMENT '创建人',
    update_by VARCHAR(64) NOT NULL COMMENT '更新人',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_rule_type (rule_type),
    INDEX idx_brand_code (brand_code),
    INDEX idx_effective_time (effective_start_time, effective_end_time),
    INDEX idx_rule_status (rule_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='拆单规则主表';

-- 10. 拆单规则版本历史表
CREATE TABLE IF NOT EXISTS t_split_rule_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    rule_code VARCHAR(64) NOT NULL COMMENT '规则编码',
    version INT NOT NULL COMMENT '版本号',
    rule_name VARCHAR(128) NOT NULL COMMENT '规则名称',
    rule_type VARCHAR(32) NOT NULL COMMENT '规则类型',
    rule_priority INT NOT NULL COMMENT '规则优先级',
    rule_config JSON NOT NULL COMMENT '规则配置JSON',
    effective_start_time DATETIME NOT NULL COMMENT '生效开始时间',
    effective_end_time DATETIME COMMENT '生效结束时间',
    version_remark VARCHAR(512) COMMENT '版本变更说明',
    create_by VARCHAR(64) NOT NULL COMMENT '创建人',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_rule_version (rule_code, version),
    INDEX idx_rule_code (rule_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='拆单规则版本历史表';

-- ============================================================
-- 拆单结果表
-- ============================================================

-- 11. 拆单结果主表
CREATE TABLE IF NOT EXISTS t_split_result (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    split_no VARCHAR(64) NOT NULL UNIQUE COMMENT '拆单流水号',
    order_code VARCHAR(32) NOT NULL COMMENT '订单号',
    order_item_id BIGINT COMMENT '订单品项ID(按品项拆单时有值)',
    split_batch_no VARCHAR(64) NOT NULL COMMENT '拆单批次号',
    calc_version INT NOT NULL DEFAULT 1 COMMENT '计算版本(重新计算时递增)',
    is_manual_process TINYINT NOT NULL DEFAULT 0 COMMENT '是否人工处理:1-是,0-否',
    process_status TINYINT NOT NULL DEFAULT 0 COMMENT '处理状态:0-待审核,1-审核中,2-审核通过,3-审核拒绝,4-申诉中,5-申诉处理完成',
    audit_status TINYINT COMMENT '审核状态:1-待审核,2-审核通过,3-审核拒绝',
    total_split_amount DECIMAL(18,2) NOT NULL DEFAULT 0 COMMENT '拆分总金额',
    verify_amount DECIMAL(18,2) NOT NULL DEFAULT 0 COMMENT '校验金额(应等于订单实付)',
    is_amount_match TINYINT COMMENT '金额是否匹配:1-是,0-否',
    abnormal_codes VARCHAR(512) COMMENT '异常编码列表(逗号分隔)',
    abnormal_reasons VARCHAR(2048) COMMENT '异常原因描述',
    rule_codes VARCHAR(1024) COMMENT '命中规则编码列表',
    remark VARCHAR(1024) COMMENT '备注',
    calc_time DATETIME NOT NULL COMMENT '计算时间',
    calc_by VARCHAR(64) COMMENT '计算人(系统自动或操作人)',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_order_code (order_code),
    INDEX idx_split_batch_no (split_batch_no),
    INDEX idx_process_status (process_status),
    INDEX idx_calc_time (calc_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='拆单结果主表';

-- 12. 拆单结果明细表 (每个咨询师的分成明细)
CREATE TABLE IF NOT EXISTS t_split_result_detail (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    split_no VARCHAR(64) NOT NULL COMMENT '拆单流水号',
    order_code VARCHAR(32) NOT NULL COMMENT '订单号',
    order_item_id BIGINT COMMENT '订单品项ID',
    consultant_code VARCHAR(32) NOT NULL COMMENT '咨询师编码',
    consultant_name VARCHAR(64) NOT NULL COMMENT '咨询师姓名',
    consultant_type TINYINT NOT NULL COMMENT '咨询师类型',
    store_code VARCHAR(32) NOT NULL COMMENT '所属门店编码',
    store_name VARCHAR(128) NOT NULL COMMENT '所属门店名称',
    ownership_type TINYINT NOT NULL COMMENT '归属类型:1-首咨,2-网电,3-现场,4-医生,5-复购',
    rule_code VARCHAR(64) COMMENT '命中规则编码',
    rule_name VARCHAR(128) COMMENT '命中规则名称',
    split_ratio DECIMAL(8,4) NOT NULL COMMENT '拆分比例',
    split_amount DECIMAL(18,2) NOT NULL COMMENT '拆分金额',
    performance_amount DECIMAL(18,2) NOT NULL COMMENT '业绩金额(可能与拆分金额不同,如跨店调整)',
    base_amount DECIMAL(18,2) NOT NULL COMMENT '计算基数',
    is_cross_store TINYINT DEFAULT 0 COMMENT '是否跨店归属:1-是,0-否',
    performance_store_code VARCHAR(32) COMMENT '业绩归属门店编码',
    performance_store_name VARCHAR(128) COMMENT '业绩归属门店名称',
    sort_order INT DEFAULT 0 COMMENT '排序号',
    remark VARCHAR(512) COMMENT '备注',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_split_no (split_no),
    INDEX idx_order_code (order_code),
    INDEX idx_consultant_code (consultant_code),
    INDEX idx_store_code (store_code),
    INDEX idx_consultant_store (consultant_code, store_code, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='拆单结果明细表';

-- ============================================================
-- 审核与申诉表
-- ============================================================

-- 13. 审核记录表
CREATE TABLE IF NOT EXISTS t_audit_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    audit_no VARCHAR(64) NOT NULL UNIQUE COMMENT '审核流水号',
    biz_type TINYINT NOT NULL COMMENT '业务类型:1-拆单审核,2-申诉审核',
    biz_no VARCHAR(64) NOT NULL COMMENT '业务单号(拆单流水号/申诉单号)',
    order_code VARCHAR(32) COMMENT '关联订单号',
    audit_level TINYINT NOT NULL DEFAULT 1 COMMENT '审核级别:1-一级,2-二级,3-三级',
    audit_status TINYINT NOT NULL DEFAULT 1 COMMENT '审核状态:1-待审核,2-审核通过,3-审核拒绝,4-已撤回',
    submit_by VARCHAR(64) NOT NULL COMMENT '提交人',
    submit_time DATETIME NOT NULL COMMENT '提交时间',
    auditor_code VARCHAR(32) COMMENT '审核人编码',
    auditor_name VARCHAR(64) COMMENT '审核人姓名',
    audit_time DATETIME COMMENT '审核时间',
    audit_opinion VARCHAR(2048) COMMENT '审核意见',
    audit_attachments TEXT COMMENT '审核附件(JSON数组)',
    adjust_detail JSON COMMENT '调整内容(JSON)',
    previous_audit_id BIGINT COMMENT '上一级审核ID',
    remark VARCHAR(1024) COMMENT '备注',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_biz (biz_type, biz_no),
    INDEX idx_audit_status (audit_status),
    INDEX idx_order_code (order_code),
    INDEX idx_auditor (auditor_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审核记录表';

-- 14. 申诉表
CREATE TABLE IF NOT EXISTS t_appeal (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    appeal_no VARCHAR(64) NOT NULL UNIQUE COMMENT '申诉单号',
    split_no VARCHAR(64) NOT NULL COMMENT '拆单流水号',
    order_code VARCHAR(32) NOT NULL COMMENT '订单号',
    appellant_code VARCHAR(32) NOT NULL COMMENT '申诉人编码',
    appellant_name VARCHAR(64) NOT NULL COMMENT '申诉人姓名',
    appellant_type TINYINT NOT NULL COMMENT '申诉人类型:1-咨询师,2-运营',
    appeal_time DATETIME NOT NULL COMMENT '申诉时间',
    appeal_type TINYINT NOT NULL COMMENT '申诉类型:1-归属异议,2-金额异议,3-规则异议,4-其他',
    appeal_reason VARCHAR(2048) NOT NULL COMMENT '申诉理由',
    appeal_attachments TEXT COMMENT '申诉附件(JSON数组)',
    expected_result VARCHAR(2048) COMMENT '期望结果',
    appeal_status TINYINT NOT NULL DEFAULT 1 COMMENT '申诉状态:1-待处理,2-处理中,3-已处理,4-已驳回,5-已撤回',
    handler_code VARCHAR(32) COMMENT '处理人编码',
    handler_name VARCHAR(64) COMMENT '处理人姓名',
    handle_time DATETIME COMMENT '处理时间',
    handle_opinion VARCHAR(2048) COMMENT '处理意见',
    handle_result TINYINT COMMENT '处理结果:1-支持申诉,2-部分支持,3-驳回申诉',
    adjust_split_no VARCHAR(64) COMMENT '调整后的拆单流水号',
    remark VARCHAR(1024) COMMENT '备注',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_appellant (appellant_code),
    INDEX idx_split_no (split_no),
    INDEX idx_order_code (order_code),
    INDEX idx_appeal_status (appeal_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='申诉表';

-- ============================================================
-- 批次处理与统计
-- ============================================================

-- 15. 批次处理表
CREATE TABLE IF NOT EXISTS t_batch_process (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    batch_no VARCHAR(64) NOT NULL UNIQUE COMMENT '批次号',
    batch_type TINYINT NOT NULL COMMENT '批次类型:1-日常拆单,2-重算拆单,3-补款拆单,4-退单重算,5-改单重算',
    brand_code VARCHAR(32) NOT NULL COMMENT '品牌编码',
    brand_name VARCHAR(128) NOT NULL COMMENT '品牌名称',
    store_code VARCHAR(32) COMMENT '门店编码(空表示全品牌)',
    store_name VARCHAR(128) COMMENT '门店名称',
    batch_date DATE NOT NULL COMMENT '批次日期',
    total_count INT NOT NULL DEFAULT 0 COMMENT '订单总数',
    success_count INT NOT NULL DEFAULT 0 COMMENT '处理成功数',
    manual_count INT NOT NULL DEFAULT 0 COMMENT '待人工处理数',
    fail_count INT NOT NULL DEFAULT 0 COMMENT '处理失败数',
    success_rate DECIMAL(8,4) COMMENT '处理成功率',
    abnormal_statistics JSON COMMENT '异常原因统计JSON',
    trigger_type TINYINT NOT NULL COMMENT '触发方式:1-定时任务,2-手动触发,3-系统事件',
    trigger_by VARCHAR(64) COMMENT '触发人',
    process_start_time DATETIME COMMENT '处理开始时间',
    process_end_time DATETIME COMMENT '处理结束时间',
    process_status TINYINT NOT NULL DEFAULT 0 COMMENT '处理状态:0-待处理,1-处理中,2-处理完成,3-处理异常',
    remark VARCHAR(1024) COMMENT '备注',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_batch_date (batch_date),
    INDEX idx_brand_store (brand_code, store_code),
    INDEX idx_process_status (process_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='批次处理表';

-- ============================================================
-- 日志与追踪
-- ============================================================

-- 16. 操作日志表
CREATE TABLE IF NOT EXISTS t_operation_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    log_no VARCHAR(64) NOT NULL UNIQUE COMMENT '日志流水号',
    trace_id VARCHAR(64) COMMENT '链路追踪ID',
    biz_type VARCHAR(32) NOT NULL COMMENT '业务类型:ORDER-订单,SPLIT-拆单,AUDIT-审核,APPEAL-申诉,RULE-规则,CUSTOMER-顾客,BATCH-批次',
    biz_no VARCHAR(64) COMMENT '业务单号',
    operation_type VARCHAR(32) NOT NULL COMMENT '操作类型:CREATE-创建,UPDATE-更新,DELETE-删除,CALC-计算,SUBMIT-提交,AUDIT-审核,APPEAL-申诉,SYNC-同步',
    operation_desc VARCHAR(512) NOT NULL COMMENT '操作描述',
    operator_code VARCHAR(32) COMMENT '操作人编码',
    operator_name VARCHAR(64) COMMENT '操作人姓名',
    operator_type TINYINT COMMENT '操作人类型:1-系统,2-人工',
    operator_ip VARCHAR(64) COMMENT '操作IP',
    before_data JSON COMMENT '变更前数据',
    after_data JSON COMMENT '变更后数据',
    diff_data JSON COMMENT '差异数据',
    request_param TEXT COMMENT '请求参数',
    response_result TEXT COMMENT '响应结果',
    cost_time BIGINT COMMENT '耗时(毫秒)',
    success TINYINT NOT NULL DEFAULT 1 COMMENT '是否成功:1-是,0-否',
    error_msg VARCHAR(2048) COMMENT '错误信息',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_trace_id (trace_id),
    INDEX idx_biz (biz_type, biz_no),
    INDEX idx_operator (operator_code),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- 17. 财务同步记录表
CREATE TABLE IF NOT EXISTS t_finance_sync (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    sync_no VARCHAR(64) NOT NULL UNIQUE COMMENT '同步流水号',
    split_no VARCHAR(64) NOT NULL COMMENT '拆单流水号',
    order_code VARCHAR(32) NOT NULL COMMENT '订单号',
    finance_voucher_no VARCHAR(64) COMMENT '财务凭证号',
    sync_type TINYINT NOT NULL COMMENT '同步类型:1-拆单结果,2-申诉调整,3-审核调整',
    sync_status TINYINT NOT NULL DEFAULT 0 COMMENT '同步状态:0-待同步,1-同步中,2-已同步,3-同步失败',
    sync_time DATETIME COMMENT '同步时间',
    sync_content JSON COMMENT '同步内容',
    finance_response TEXT COMMENT '财务系统响应',
    retry_count INT DEFAULT 0 COMMENT '重试次数',
    last_retry_time DATETIME COMMENT '最后重试时间',
    error_msg VARCHAR(2048) COMMENT '错误信息',
    remark VARCHAR(1024) COMMENT '备注',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_split_no (split_no),
    INDEX idx_order_code (order_code),
    INDEX idx_sync_status (sync_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='财务同步记录表';

-- 18. 异常编码字典表
CREATE TABLE IF NOT EXISTS t_abnormal_code (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    abnormal_code VARCHAR(32) NOT NULL UNIQUE COMMENT '异常编码',
    abnormal_name VARCHAR(128) NOT NULL COMMENT '异常名称',
    abnormal_type TINYINT NOT NULL COMMENT '异常类型:1-数据缺失,2-规则冲突,3-角色冲突,4-数据异常,5-系统异常',
    abnormal_level TINYINT NOT NULL DEFAULT 2 COMMENT '异常级别:1-警告(自动处理),2-需人工处理,3-严重(阻断)',
    description VARCHAR(1024) COMMENT '异常描述',
    handle_suggestion VARCHAR(1024) COMMENT '处理建议',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态:1-启用,0-停用',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_abnormal_type (abnormal_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='异常编码字典表';

-- ============================================================
-- 初始化数据
-- ============================================================

-- 初始化异常编码
INSERT INTO t_abnormal_code (abnormal_code, abnormal_name, abnormal_type, abnormal_level, description, handle_suggestion) VALUES
('DATA_001', '顾客来源缺失', 1, 2, '订单缺少顾客来源信息，无法确定首咨归属口径', '请在CRM系统中补全顾客来源信息后重试'),
('DATA_002', '首咨咨询师缺失', 1, 2, '未找到顾客的首咨咨询师信息', '请在顾客档案中维护首咨咨询师'),
('DATA_003', '订单角色信息缺失', 1, 2, '订单缺少必要的角色关联信息（如网电/现场/医生）', '请补全订单中的角色信息'),
('ROLE_001', '角色冲突-多首咨', 3, 2, '检测到多个首咨咨询师存在归属关系', '请人工确认首咨咨询师归属'),
('ROLE_002', '角色冲突-跨店同角色', 3, 2, '同一角色在不同门店均有归属记录', '请根据业务规则确认归属门店'),
('RULE_001', '规则匹配冲突', 2, 2, '多条规则同时命中且优先级相同', '请检查规则配置或调整规则优先级'),
('RULE_002', '未匹配到规则', 2, 2, '当前订单未匹配到任何适用的拆单规则', '请配置相应的拆单规则或人工处理'),
('AMOUNT_001', '拆单金额不匹配', 4, 2, '拆分明细金额汇总与订单实付金额不一致', '请检查规则计算逻辑或人工调整'),
('SYS_001', '规则引擎异常', 5, 3, '拆单规则计算引擎发生异常', '请联系技术支持排查');

-- 初始化测试门店
INSERT INTO t_store (store_code, store_name, brand_code, brand_name, region_code, region_name) VALUES
('ST001', '上海旗舰店', 'BR001', '美丽集团', 'R001', '华东区'),
('ST002', '北京朝阳店', 'BR001', '美丽集团', 'R002', '华北区'),
('ST003', '广州天河店', 'BR001', '美丽集团', 'R003', '华南区'),
('ST004', '深圳南山店', 'BR001', '美丽集团', 'R003', '华南区');

-- 初始化测试咨询师
INSERT INTO t_consultant (consultant_code, consultant_name, consultant_type, store_code, store_name, dept_code, dept_name, employee_no) VALUES
('C001', '张美丽', 1, 'ST001', '上海旗舰店', 'D001', '咨询部', 'E001'),
('C002', '李婷婷', 2, 'ST001', '上海旗舰店', 'D002', '网电部', 'E002'),
('C003', '王医生', 4, 'ST001', '上海旗舰店', 'D003', '医疗部', 'E003'),
('C004', '赵咨询', 3, 'ST001', '上海旗舰店', 'D001', '咨询部', 'E004'),
('C005', '陈主任', 4, 'ST002', '北京朝阳店', 'D003', '医疗部', 'E005'),
('C006', '刘顾问', 1, 'ST002', '北京朝阳店', 'D001', '咨询部', 'E006');

-- 初始化测试品项
INSERT INTO t_item (item_code, item_name, item_category, item_type, brand_code, original_price) VALUES
('I001', '双眼皮手术', '整形手术', 'SURGERY', 'BR001', 8800.00),
('I002', '玻尿酸注射', '注射美容', 'INJECT', 'BR001', 3800.00),
('I003', '光子嫩肤', '皮肤美容', 'SKIN', 'BR001', 1280.00),
('I004', '隆鼻手术', '整形手术', 'SURGERY', 'BR001', 12800.00),
('I005', '瘦脸针', '注射美容', 'INJECT', 'BR001', 2800.00);
