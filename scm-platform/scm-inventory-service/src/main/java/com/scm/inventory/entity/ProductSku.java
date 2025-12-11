package com.scm.inventory.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("product_sku")
public class ProductSku {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long tenantId;
    private String skuCode;
    private String skuName;
    private String category;
    private String unit;
    private String spec;
    private Date createTime;
    private Date updateTime;
}
