package com.scm.purchase.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 采购入库单实体
 */
@Data
@TableName("purchase_inbound")
public class PurchaseInbound implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 租户ID
     */
    private Long tenantId;

    /**
     * 入库单号
     */
    private String inboundNo;

    /**
     * 采购订单ID
     */
    private Long orderId;

    /**
     * 采购订单明细ID
     */
    private Long orderItemId;

    /**
     * 入库仓库ID
     */
    private Long warehouseId;

    /**
     * 本次入库数量
     */
    private BigDecimal inboundQuantity;

    /**
     * 本次入库单价
     */
    private BigDecimal inboundUnitPrice;

    /**
     * 入库时间
     */
    private LocalDateTime inboundTime;

    /**
     * 操作人
     */
    private String operator;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}