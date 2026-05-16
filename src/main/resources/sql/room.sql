-- ============================================================
-- 座位表 (room)
-- 用途：存储门店座位/桌位分类信息
-- 数据库：MySQL 8.0+
-- ============================================================

CREATE TABLE IF NOT EXISTS `room` (
    `id`        INT             NOT NULL AUTO_INCREMENT  COMMENT '座位ID，主键自增',
    `category`  VARCHAR(50)     NOT NULL                 COMMENT '座位类别',
    `status`    VARCHAR(20)     NOT NULL DEFAULT '空闲'  COMMENT '座位状态：空闲/已占用/已预订',
    PRIMARY KEY (`id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='座位表';

-- ============================================================
-- 示例数据
-- ============================================================
INSERT INTO `room` (`id`, `category`, `status`) VALUES
(1,  '单人座', '空闲'),
(2,  '单人座', '空闲'),
(3,  '双人座', '空闲'),
(4,  '双人座', '空闲'),
(5,  '双人座', '已占用'),
(6,  '四人座', '空闲'),
(7,  '四人座', '空闲'),
(8,  '卡座',   '已预订'),
(9,  '卡座',   '空闲'),
(10, '包厢',   '空闲');
