-- 智能快递柜管理系统升级脚本
-- 适用于已经导入旧版 schema.sql 的 smart_locker 数据库。

USE smart_locker;

SET @schema_name = DATABASE();

SET @sql = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE express_package ADD COLUMN package_size VARCHAR(20) NOT NULL DEFAULT ''MEDIUM'' COMMENT ''包裹尺寸：SMALL-小件，MEDIUM-中件，LARGE-大件'' AFTER compartment_id',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @schema_name AND TABLE_NAME = 'express_package' AND COLUMN_NAME = 'package_size'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE express_package ADD COLUMN notification_status VARCHAR(20) DEFAULT ''PENDING'' COMMENT ''通知状态：PENDING-待通知，SENT-已通知，FAILED-通知失败'' AFTER package_status',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @schema_name AND TABLE_NAME = 'express_package' AND COLUMN_NAME = 'notification_status'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE express_package ADD COLUMN reminder_count INT DEFAULT 0 COMMENT ''提醒次数'' AFTER notification_status',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @schema_name AND TABLE_NAME = 'express_package' AND COLUMN_NAME = 'reminder_count'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE express_package ADD COLUMN exception_reason VARCHAR(200) COMMENT ''异常原因'' AFTER reminder_count',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @schema_name AND TABLE_NAME = 'express_package' AND COLUMN_NAME = 'exception_reason'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

CREATE TABLE IF NOT EXISTS notification_record (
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

UPDATE express_package SET notification_status = 'SENT' WHERE notification_status IS NULL;
UPDATE express_package SET reminder_count = 0 WHERE reminder_count IS NULL;
