-- 仓库表
CREATE TABLE `warehouse` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `tenant_id` bigint NOT NULL COMMENT '租户ID',
  `warehouse_code` varchar(50) NOT NULL COMMENT '仓库编码',
  `warehouse_name` varchar(100) NOT NULL COMMENT '仓库名称',
  `location` varchar(255) DEFAULT NULL COMMENT '仓库地址',
  `manager` varchar(50) DEFAULT NULL COMMENT '负责人',
  `status` tinyint DEFAULT '1' COMMENT '状态（1:启用，0:停用）',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tenant_warehouse_code` (`tenant_id`,`warehouse_code`) COMMENT '租户下仓库编码唯一'
) ENGINE=InnoDB COMMENT='仓库信息表';

-- 商品SKU表
CREATE TABLE `product_sku` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `tenant_id` bigint NOT NULL COMMENT '租户ID',
  `sku_code` varchar(50) NOT NULL COMMENT 'SKU编码',
  `sku_name` varchar(200) NOT NULL COMMENT 'SKU名称',
  `category` varchar(100) DEFAULT NULL COMMENT '商品分类',
  `unit` varchar(20) DEFAULT NULL COMMENT '计量单位',
  `spec` varchar(255) DEFAULT NULL COMMENT '规格',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tenant_sku_code` (`tenant_id`,`sku_code`) COMMENT '租户下SKU编码唯一'
) ENGINE=InnoDB COMMENT='商品SKU表';

-- 库存表（实时库存快照）
CREATE TABLE `inventory` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `tenant_id` bigint NOT NULL COMMENT '租户ID',
  `warehouse_id` bigint NOT NULL COMMENT '仓库ID',
  `sku_id` bigint NOT NULL COMMENT 'SKU ID',
  `quantity` decimal(15,4) NOT NULL DEFAULT '0.0000' COMMENT '可用库存数量',
  `locked_quantity` decimal(15,4) NOT NULL DEFAULT '0.0000' COMMENT '锁定库存数量',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tenant_warehouse_sku` (`tenant_id`,`warehouse_id`,`sku_id`) COMMENT '租户-仓库-SKU唯一索引'
) ENGINE=InnoDB COMMENT='库存表';

-- 库存流水表（记录所有变动）
CREATE TABLE `inventory_transaction` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `tenant_id` bigint NOT NULL COMMENT '租户ID',
  `transaction_code` varchar(50) NOT NULL COMMENT '流水号',
  `transaction_type` tinyint NOT NULL COMMENT '流水类型（1:采购入库，2:销售出库，3:盘盈，4:盘亏，5:调拨出，6:调拨入等）',
  `warehouse_id` bigint NOT NULL COMMENT '仓库ID',
  `sku_id` bigint NOT NULL COMMENT 'SKU ID',
  `quantity` decimal(15,4) NOT NULL COMMENT '变动数量（正数表示增加，负数表示减少）',
  `before_quantity` decimal(15,4) DEFAULT NULL COMMENT '变动前库存',
  `after_quantity` decimal(15,4) DEFAULT NULL COMMENT '变动后库存',
  `business_order_no` varchar(100) DEFAULT NULL COMMENT '关联业务单号（如采购单号、销售单号）',
  `operator` varchar(50) DEFAULT NULL COMMENT '操作人',
  `operation_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  KEY `idx_tenant_warehouse_sku` (`tenant_id`,`warehouse_id`,`sku_id`) COMMENT '查询索引'
) ENGINE=InnoDB COMMENT='库存流水表';
