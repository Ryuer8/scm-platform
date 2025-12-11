package com.scm.sales.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.scm.sales.entity.SalesOrderItem;
import com.scm.sales.mapper.SalesOrderItemMapper;
import com.scm.sales.service.ISalesOrderItemService;
import org.springframework.stereotype.Service;

/**
 * 销售订单明细服务实现
 */
@Service
public class SalesOrderItemServiceImpl extends ServiceImpl<SalesOrderItemMapper, SalesOrderItem> implements ISalesOrderItemService {
}
