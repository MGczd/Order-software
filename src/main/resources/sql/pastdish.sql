-- ============================================================ 
-- 已结账菜品表 (pastdish) 
-- 用途：存储已结账的订单明细，通过 orderid 关联 bill 表
-- ============================================================ 

SET NAMES utf8mb4; 
SET FOREIGN_KEY_CHECKS = 0; 

DROP TABLE IF EXISTS `pastdish`; 
CREATE TABLE `pastdish`  ( 
  `id` int NOT NULL AUTO_INCREMENT, 
  `orderid` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '订单编号，格式YYYYMMDD+2位序号', 
  `bill_id` int NULL DEFAULT NULL COMMENT '账单ID，关联bill表', 
  `seatid` int NULL DEFAULT NULL COMMENT '座位ID', 
  `dishid` int NULL DEFAULT NULL COMMENT '菜品ID，关联menu表', 
  `dishprice` decimal(10, 2) NULL DEFAULT NULL COMMENT '菜品单价', 
  `dishsum` int NULL DEFAULT NULL COMMENT '菜品数量', 
  `comment` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注', 
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_orderid` (`orderid`),
  KEY `idx_bill_id` (`bill_id`)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic; 

SET FOREIGN_KEY_CHECKS = 1;
