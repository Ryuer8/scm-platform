package com.scm.purchase.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 采购订单表实体
 */
@Data
@TableName("purchase_order")
public class PurchaseOrder implements Serializable {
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
     * 采购订单号
     */
    private String orderNo;

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 预计订单总金额
     */
    private BigDecimal estimatedTotalAmount;

    /**
     * 实际订单总金额
     */
    private BigDecimal actualTotalAmount;

    /**
     * 订单状态（1:草稿，2:已提交，3:已审核，4:部分入库，5:已完成，6:已关闭）
     */
    private Integer orderStatus;

    /**
     * 付款状态（0:未付款，1:已付款）
     */
    private Integer paymentStatus;

    /**
     * 预计到货日期
     */
    private LocalDate expectedArrivalDate;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建人
     */
    private String creator;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}