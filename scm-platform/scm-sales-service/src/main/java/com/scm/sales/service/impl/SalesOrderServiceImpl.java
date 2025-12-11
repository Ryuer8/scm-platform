package com.scm.sales.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.scm.sales.entity.SalesOrder;
import com.scm.sales.mapper.SalesOrderMapper;
import com.scm.sales.service.ISalesOrderService;
import org.springframework.stereotype.Service;

/**
 * 销售订单服务实现
 */
@Service
public class SalesOrderServiceImpl extends ServiceImpl<SalesOrderMapper, SalesOrder> implements ISalesOrderService {
}
