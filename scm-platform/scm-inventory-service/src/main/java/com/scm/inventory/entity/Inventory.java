package com.scm.inventory.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("inventory")
public class Inventory {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long tenantId;
    private Long warehouseId;
    private Long skuId;
    private BigDecimal quantity;
    private BigDecimal lockedQuantity;
    private Date createTime;
    private Date updateTime;
}
