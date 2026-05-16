CREATE TABLE IF NOT EXISTS `user` (
    `id`       INT AUTO_INCREMENT PRIMARY KEY,
    `username` VARCHAR(50)  DEFAULT '' COMMENT '用户名/昵称',
    `email`    VARCHAR(100) NOT NULL COMMENT '邮箱',
    `phone`    VARCHAR(20)  DEFAULT '' COMMENT '手机号',
    `password` VARCHAR(200) NOT NULL DEFAULT '' COMMENT '密码',
    `image`    VARCHAR(500) DEFAULT '' COMMENT '头像路径',
    UNIQUE INDEX `idx_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 如果表已存在，缺少 image 列，请手动执行：
-- ALTER TABLE `user` ADD COLUMN `image` VARCHAR(500) DEFAULT '' COMMENT '头像路径' AFTER `password`;
