package com.scm.sales.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.scm.sales.entity.OrderLogistics;
import org.apache.ibatis.annotations.Mapper;

/**
 * 订单物流表Mapper
 */
@Mapper
public interface OrderLogisticsMapper extends BaseMapper<OrderLogistics> {
}