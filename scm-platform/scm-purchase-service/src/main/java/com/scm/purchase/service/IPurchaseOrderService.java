package com.scm.purchase.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.scm.purchase.entity.PurchaseOrder;

/**
 * 采购订单表Service接口
 */
public interface IPurchaseOrderService extends IService<PurchaseOrder> {
    /**
     * 创建采购订单
     * @param purchaseOrder 采购订单信息
     * @return 创建结果
     */
    boolean createPurchaseOrder(PurchaseOrder purchaseOrder);
}