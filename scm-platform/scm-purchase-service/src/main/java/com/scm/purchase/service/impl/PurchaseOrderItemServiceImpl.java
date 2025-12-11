package com.scm.purchase.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.scm.purchase.entity.PurchaseOrderItem;
import com.scm.purchase.mapper.PurchaseOrderItemMapper;
import com.scm.purchase.service.IPurchaseOrderItemService;
import org.springframework.stereotype.Service;

/**
 * 采购订单明细Service实现
 */
@Service
public class PurchaseOrderItemServiceImpl extends ServiceImpl<PurchaseOrderItemMapper, PurchaseOrderItem> implements IPurchaseOrderItemService {
}