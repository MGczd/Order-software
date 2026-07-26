-- menu table schema for fgcoffee

CREATE TABLE IF NOT EXISTS `menu` (
    `id`          INT AUTO_INCREMENT PRIMARY KEY,
    `name`        VARCHAR(100)  NOT NULL COMMENT '菜品名称',
    `description` VARCHAR(500)  DEFAULT '' COMMENT '菜品描述',
    `price`       DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '价格',
    `category`    VARCHAR(50)   NOT NULL DEFAULT '' COMMENT '品类',
    `image`       VARCHAR(500)  DEFAULT '' COMMENT '图片URL',
    `status`      TINYINT       DEFAULT 1 COMMENT '状态: 1上架 0下架',
    `inventory_quantity` INT      DEFAULT -1 COMMENT '库存数量，-1表示无限',
    INDEX `idx_category` (`category`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜品表';

-- Add image column if table already existed without it
-- Safe to run even if column already exists (MySQL ignores DROP COLUMN if not exist)
-- Unfortunately MySQL doesn't have IF NOT EXISTS for ALTER ADD COLUMN,
-- so use a stored procedure approach:
DROP PROCEDURE IF EXISTS add_image_column_if_not_exists;

DELIMITER $$
CREATE PROCEDURE add_image_column_if_not_exists()
BEGIN
    IF NOT EXISTS (
        SELECT * FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = 'fgcoffee'
          AND TABLE_NAME = 'menu'
          AND COLUMN_NAME = 'image'
    ) THEN
        ALTER TABLE `menu` ADD COLUMN `image` VARCHAR(500) DEFAULT '' COMMENT '图片URL' AFTER `category`;
    END IF;
END$$
DELIMITER ;

CALL add_image_column_if_not_exists();
DROP PROCEDURE IF EXISTS add_image_column_if_not_exists;
