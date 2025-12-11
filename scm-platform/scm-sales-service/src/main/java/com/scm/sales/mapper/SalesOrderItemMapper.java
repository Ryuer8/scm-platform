package com.scm.sales.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.scm.sales.entity.SalesOrderItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * 销售订单明细表Mapper
 */
@Mapper
public interface SalesOrderItemMapper extends BaseMapper<SalesOrderItem> {
}