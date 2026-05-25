-- 智能快递柜管理系统数据库初始化脚本

-- 创建数据库
CREATE DATABASE IF NOT EXISTS smart_locker DEFAULT CHARSET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE smart_locker;

-- 快递公司表
CREATE TABLE express_company (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    company_name VARCHAR(100) NOT NULL COMMENT '快递公司名称',
    company_code VARCHAR(50) NOT NULL UNIQUE COMMENT '快递公司编码',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    contact_address VARCHAR(200) COMMENT '联系地址',
    status TINYINT DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除'
) COMMENT='快递公司表';

-- 智能柜格表
CREATE TABLE locker_compartment (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    compartment_code VARCHAR(50) NOT NULL UNIQUE COMMENT '柜格编号',
    compartment_size VARCHAR(20) NOT NULL COMMENT '柜格尺寸：SMALL/MEDIUM/LARGE',
    compartment_status VARCHAR(20) DEFAULT 'AVAILABLE' COMMENT '柜格状态：AVAILABLE-可用，OCCUPIED-占用，MAINTENANCE-维护',
    locker_id VARCHAR(50) NOT NULL COMMENT '快递柜ID',
    floor_number INT DEFAULT 1 COMMENT '层数',
    position_number INT NOT NULL COMMENT '位置编号',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除'
) COMMENT='智能柜格表';

-- 快递包裹表
CREATE TABLE express_package (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    tracking_number VARCHAR(100) NOT NULL UNIQUE COMMENT '快递单号',
    pickup_code VARCHAR(10) NOT NULL COMMENT '取件码',
    sender_name VARCHAR(50) NOT NULL COMMENT '寄件人姓名',
    sender_phone VARCHAR(20) NOT NULL COMMENT '寄件人电话',
    recipient_name VARCHAR(50) NOT NULL COMMENT '收件人姓名',
    recipient_phone VARCHAR(20) NOT NULL COMMENT '收件人电话',
    recipient_address VARCHAR(200) COMMENT '收件人地址',
    express_company_id BIGINT NOT NULL COMMENT '快递公司ID',
    compartment_id BIGINT COMMENT '柜格ID',
    package_size VARCHAR(20) NOT NULL DEFAULT 'MEDIUM' COMMENT '包裹尺寸：SMALL-小件，MEDIUM-中件，LARGE-大件',
    package_status VARCHAR(20) DEFAULT 'DEPOSITED' COMMENT '包裹状态：DEPOSITED-已存放，PICKED_UP-已取走，EXPIRED-已过期，EXCEPTION-异常件',
    notification_status VARCHAR(20) DEFAULT 'PENDING' COMMENT '通知状态：PENDING-待通知，SENT-已通知，FAILED-通知失败',
    reminder_count INT DEFAULT 0 COMMENT '提醒次数',
    exception_reason VARCHAR(200) COMMENT '异常原因',
    deposit_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '存放时间',
    pickup_time DATETIME COMMENT '取件时间',
    expire_time DATETIME COMMENT '过期时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    FOREIGN KEY (express_company_id) REFERENCES express_company(id),
    FOREIGN KEY (compartment_id) REFERENCES locker_compartment(id)
) COMMENT='快递包裹表';

-- 通知与预警记录表
CREATE TABLE notification_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    package_id BIGINT COMMENT '包裹ID',
    tracking_number VARCHAR(100) COMMENT '快递单号',
    recipient_phone VARCHAR(20) COMMENT '收件人电话',
    notification_type VARCHAR(30) NOT NULL COMMENT '通知类型：DEPOSIT-存件通知，EXPIRING-临期提醒，EXPIRED-超期提醒，EXCEPTION-异常通知',
    notification_content VARCHAR(300) NOT NULL COMMENT '通知内容',
    send_status VARCHAR(20) DEFAULT 'SENT' COMMENT '发送状态：SENT-已发送，FAILED-失败',
    send_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    FOREIGN KEY (package_id) REFERENCES express_package(id)
) COMMENT='通知与预警记录表';

-- 操作日志表
CREATE TABLE operation_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    operation_type VARCHAR(50) NOT NULL COMMENT '操作类型：DEPOSIT-存放，PICKUP-取件，MAINTAIN-维护',
    operator VARCHAR(50) COMMENT '操作员',
    target_id BIGINT COMMENT '目标ID（包裹ID或柜格ID）',
    target_type VARCHAR(20) COMMENT '目标类型：PACKAGE-包裹，COMPARTMENT-柜格',
    operation_desc VARCHAR(200) COMMENT '操作描述',
    operation_result VARCHAR(20) DEFAULT 'SUCCESS' COMMENT '操作结果：SUCCESS-成功，FAILED-失败',
    operation_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    ip_address VARCHAR(50) COMMENT 'IP地址',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除'
) COMMENT='操作日志表';

-- 系统管理员表
CREATE TABLE sys_admin (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '管理员用户名',
    password VARCHAR(255) NOT NULL COMMENT '加密后的密码',
    salt VARCHAR(50) COMMENT '密码盐值',
    real_name VARCHAR(50) COMMENT '真实姓名',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    status TINYINT DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
    last_login_time DATETIME COMMENT '最后登录时间',
    last_login_ip VARCHAR(50) COMMENT '最后登录IP',
    login_count INT DEFAULT 0 COMMENT '登录次数',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除'
) COMMENT='系统管理员表';

-- 插入初始数据

-- 插入快递公司数据
INSERT INTO express_company (company_name, company_code, contact_phone, contact_address) VALUES
('顺丰速运', 'SF', '95338', '深圳市福田区'),
('中通快递', 'ZTO', '95311', '上海市青浦区'),
('圆通速递', 'YTO', '95554', '上海市青浦区'),
('申通快递', 'STO', '95543', '上海市奉贤区'),
('韵达速递', 'YD', '95546', '上海市青浦区'),
('京东物流', 'JD', '950616', '北京市大兴区'),
('百世快递', 'BEST', '400-885-6561', '杭州市余杭区');

-- 插入柜格数据（模拟一个3层15个柜格的快递柜）
INSERT INTO locker_compartment (compartment_code, compartment_size, locker_id, floor_number, position_number) VALUES
-- 第一层（大柜格）
('L001-01', 'LARGE', 'L001', 1, 1),
('L001-02', 'LARGE', 'L001', 1, 2),
('L001-03', 'LARGE', 'L001', 1, 3),
('L001-04', 'LARGE', 'L001', 1, 4),
('L001-05', 'LARGE', 'L001', 1, 5),
-- 第二层（中柜格）
('L001-06', 'MEDIUM', 'L001', 2, 1),
('L001-07', 'MEDIUM', 'L001', 2, 2),
('L001-08', 'MEDIUM', 'L001', 2, 3),
('L001-09', 'MEDIUM', 'L001', 2, 4),
('L001-10', 'MEDIUM', 'L001', 2, 5),
-- 第三层（小柜格）
('L001-11', 'SMALL', 'L001', 3, 1),
('L001-12', 'SMALL', 'L001', 3, 2),
('L001-13', 'SMALL', 'L001', 3, 3),
('L001-14', 'SMALL', 'L001', 3, 4),
('L001-15', 'SMALL', 'L001', 3, 5);

-- 模拟真实运行状态：占用柜格、维护柜格
UPDATE locker_compartment SET compartment_status = 'OCCUPIED' WHERE id IN (1, 6, 11);
UPDATE locker_compartment SET compartment_status = 'MAINTENANCE' WHERE id IN (2, 12);

-- 插入一些测试包裹数据
INSERT INTO express_package (tracking_number, pickup_code, sender_name, sender_phone, recipient_name, recipient_phone, recipient_address, express_company_id, compartment_id, package_size, package_status, notification_status, reminder_count, expire_time) VALUES
('SF1234567890', '123456', '张三', '13800138001', '李四', '13800138002', '北京市朝阳区测试地址1号', 1, 1, 'LARGE', 'DEPOSITED', 'SENT', 0, DATE_ADD(NOW(), INTERVAL 3 DAY)),
('ZTO9876543210', '789012', '王五', '13800138003', '赵六', '13800138004', '上海市浦东新区测试地址2号', 2, 6, 'MEDIUM', 'DEPOSITED', 'SENT', 1, DATE_ADD(NOW(), INTERVAL 12 HOUR)),
('YTO5555666677', '456789', '钱七', '13800138005', '孙八', '13800138006', '广州市天河区测试地址3号', 3, 11, 'SMALL', 'EXPIRED', 'SENT', 2, DATE_SUB(NOW(), INTERVAL 1 DAY));

INSERT INTO notification_record (package_id, tracking_number, recipient_phone, notification_type, notification_content, send_status, send_time) VALUES
(1, 'SF1234567890', '13800138002', 'DEPOSIT', '您的快递已存入柜格L001-01，取件码：123456', 'SENT', NOW()),
(2, 'ZTO9876543210', '13800138004', 'EXPIRING', '您的快递将在24小时内到期，请及时取件，取件码：789012', 'SENT', NOW()),
(3, 'YTO5555666677', '13800138006', 'EXPIRED', '您的快递已超期，请尽快联系管理员处理，单号：YTO5555666677', 'SENT', NOW());

-- 插入默认管理员账号（密码：admin123，使用PasswordUtil.simpleEncrypt加密）
INSERT INTO sys_admin (username, password, real_name, email, status) VALUES
('admin', 'e6daa3a137939da5cc63e4aa1741976f', '系统管理员', 'admin@smartlocker.com', 1);
