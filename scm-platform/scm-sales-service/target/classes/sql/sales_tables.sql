-- 客户表
CREATE TABLE `customer` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `tenant_id` bigint NOT NULL COMMENT '租户ID',
  `customer_code` varchar(50) NOT NULL COMMENT '客户编码',
  `customer_name` varchar(100) NOT NULL COMMENT '客户名称',
  `contact_person` varchar(50) DEFAULT NULL COMMENT '联系人',
  `contact_phone` varchar(20) DEFAULT NULL COMMENT '联系电话',
  `address` varchar(255) DEFAULT NULL COMMENT '地址',
  `customer_level` tinyint DEFAULT '1' COMMENT '客户等级',
  `status` tinyint DEFAULT '1' COMMENT '状态（1:启用，0:停用）',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tenant_customer_code` (`tenant_id`,`customer_code`) COMMENT '租户下客户编码唯一'
) ENGINE=InnoDB COMMENT='客户信息表';

-- 销售订单主表
CREATE TABLE `sales_order` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `tenant_id` bigint NOT NULL COMMENT '租户ID',
  `order_no` varchar(50) NOT NULL COMMENT '销售订单号',
  `customer_id` bigint NOT NULL COMMENT '客户ID',
  `total_amount` decimal(15,2) NOT NULL COMMENT '订单总金额',
  `discount_amount` decimal(15,2) DEFAULT '0.00' COMMENT '折扣金额',
  `payable_amount` decimal(15,2) NOT NULL COMMENT '应付金额',
  `order_status` tinyint NOT NULL DEFAULT '1' COMMENT '订单状态（1:待审核, 2:待发货, 3:已发货, 4:已完成, 5:已取消）',
  `order_source` tinyint DEFAULT NULL COMMENT '订单来源（1:线下，2:电商平台A，3:电商平台B）',
  `payment_status` tinyint DEFAULT '0' COMMENT '支付状态（0:未支付，1:已支付）',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `creator` varchar(50) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`) COMMENT '订单号唯一',
  KEY `idx_tenant_customer` (`tenant_id`,`customer_id`) COMMENT '租户客户查询索引'
) ENGINE=InnoDB COMMENT='销售订单主表';

-- 销售订单明细表
CREATE TABLE `sales_order_item` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `tenant_id` bigint NOT NULL COMMENT '租户ID',
  `order_id` bigint NOT NULL COMMENT '订单主表ID',
  `sku_id` bigint NOT NULL COMMENT 'SKU ID',
  `sku_code` varchar(50) DEFAULT NULL COMMENT 'SKU编码（冗余）',
  `sku_name` varchar(200) DEFAULT NULL COMMENT 'SKU名称（冗余）',
  `quantity` decimal(10,4) NOT NULL COMMENT '销售数量',
  `unit_price` decimal(15,4) NOT NULL COMMENT '销售单价',
  `subtotal` decimal(15,2) NOT NULL COMMENT '小计金额',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`) COMMENT '订单ID索引'
) ENGINE=InnoDB COMMENT='销售订单明细表';

-- 订单物流表
CREATE TABLE `order_logistics` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `tenant_id` bigint NOT NULL COMMENT '租户ID',
  `order_id` bigint NOT NULL COMMENT '订单主表ID',
  `logistics_no` varchar(100) DEFAULT NULL COMMENT '物流单号',
  `logistics_company` varchar(100) DEFAULT NULL COMMENT '物流公司',
  `shipping_time` datetime DEFAULT NULL COMMENT '发货时间',
  `receiver` varchar(50) DEFAULT NULL COMMENT '收货人',
  `receiver_phone` varchar(20) DEFAULT NULL COMMENT '收货电话',
  `receiver_address` varchar(255) DEFAULT NULL COMMENT '收货地址',
  `current_status` varchar(50) DEFAULT NULL COMMENT '当前物流状态',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_id` (`order_id`) COMMENT '订单ID唯一（一个订单对应一条主物流记录）'
) ENGINE=InnoDB COMMENT='订单物流表';