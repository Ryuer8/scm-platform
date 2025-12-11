package com.scm.inventory.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("warehouse")
public class Warehouse {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long tenantId;
    private String warehouseCode;
    private String warehouseName;
    private String location;
    private String manager;
    private Integer status;
    private Date createTime;
    private Date updateTime;
}
