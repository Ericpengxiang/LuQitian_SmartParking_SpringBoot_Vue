-- 智慧停车管理系统数据库脚本 (MySQL 5.7)
-- 字符集: UTF8MB4

CREATE DATABASE IF NOT EXISTS parking DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE parking;

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `username` VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    `password` VARCHAR(100) NOT NULL COMMENT '密码',
    `role` VARCHAR(20) NOT NULL DEFAULT 'user' COMMENT '角色: admin/user',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0禁用/1正常',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_username (`username`),
    INDEX idx_role (`role`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 车位表
CREATE TABLE IF NOT EXISTS `parking_space` (
    `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `space_no` VARCHAR(20) NOT NULL UNIQUE COMMENT '车位编号',
    `floor` INT NOT NULL DEFAULT 1 COMMENT '楼层',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态: 0空闲/1占用/2预约中',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_status (`status`),
    INDEX idx_floor (`floor`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='车位表';

-- 预约表
CREATE TABLE IF NOT EXISTS `reservation` (
    `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `space_id` BIGINT NOT NULL COMMENT '车位ID',
    `start_time` DATETIME NOT NULL COMMENT '预约开始时间',
    `end_time` DATETIME NOT NULL COMMENT '预约结束时间',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态: 0待使用/1已完成/2已取消',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_user_id (`user_id`),
    INDEX idx_space_id (`space_id`),
    INDEX idx_status (`status`),
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`),
    FOREIGN KEY (`space_id`) REFERENCES `parking_space`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约表';

-- 订单表
CREATE TABLE IF NOT EXISTS `order_info` (
    `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `space_id` BIGINT NOT NULL COMMENT '车位ID',
    `reservation_id` BIGINT DEFAULT NULL COMMENT '预约ID(可为空)',
    `entry_time` DATETIME NOT NULL COMMENT '入场时间',
    `exit_time` DATETIME DEFAULT NULL COMMENT '出场时间',
    `duration` INT DEFAULT 0 COMMENT '停车时长(分钟)',
    `amount` DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '金额',
    `pay_status` TINYINT NOT NULL DEFAULT 0 COMMENT '支付状态: 0未支付/1已支付',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_user_id (`user_id`),
    INDEX idx_space_id (`space_id`),
    INDEX idx_create_time (`create_time`),
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`),
    FOREIGN KEY (`space_id`) REFERENCES `parking_space`(`id`),
    FOREIGN KEY (`reservation_id`) REFERENCES `reservation`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 插入默认管理员 (密码: admin123)
INSERT INTO `user` (`username`, `password`, `role`, `phone`, `status`) 
VALUES ('admin', 'admin123', 'admin', '13800000000', 1);

-- 插入示例车位
INSERT INTO `parking_space` (`space_no`, `floor`, `status`) VALUES
('A-001', 1, 0), ('A-002', 1, 0), ('A-003', 1, 0),
('B-001', 2, 0), ('B-002', 2, 0), ('B-003', 2, 0);
