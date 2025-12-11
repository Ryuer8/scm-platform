package com.scm.sales.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.scm.sales.entity.SalesOrder;
import org.apache.ibatis.annotations.Mapper;

/**
 * 销售订单主表Mapper
 */
@Mapper
public interface SalesOrderMapper extends BaseMapper<SalesOrder> {
}