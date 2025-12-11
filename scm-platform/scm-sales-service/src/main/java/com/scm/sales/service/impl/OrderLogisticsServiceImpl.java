package com.scm.sales.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.scm.sales.entity.OrderLogistics;
import com.scm.sales.mapper.OrderLogisticsMapper;
import com.scm.sales.service.IOrderLogisticsService;
import org.springframework.stereotype.Service;

/**
 * 订单物流服务实现
 */
@Service
public class OrderLogisticsServiceImpl extends ServiceImpl<OrderLogisticsMapper, OrderLogistics> implements IOrderLogisticsService {
}
