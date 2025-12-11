package com.scm.purchase.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.scm.purchase.entity.PurchaseOrder;
import com.scm.purchase.mapper.PurchaseOrderMapper;
import com.scm.purchase.service.IPurchaseOrderService;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 采购订单表Service实现
 */
@Service
public class PurchaseOrderServiceImpl extends ServiceImpl<PurchaseOrderMapper, PurchaseOrder> implements IPurchaseOrderService {

    /**
     * 创建采购订单
     * @param purchaseOrder 采购订单信息
     * @return 创建结果
     */
    @Override
    public boolean createPurchaseOrder(PurchaseOrder purchaseOrder) {
        // 设置默认订单状态为草稿
        purchaseOrder.setOrderStatus(1);
        
        // 生成订单号
        String orderNo = "PO" + LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        purchaseOrder.setOrderNo(orderNo);
        
        // 设置默认付款状态为未付款
        purchaseOrder.setPaymentStatus(0);
        
        // 设置创建时间和更新时间
        LocalDateTime now = LocalDateTime.now();
        purchaseOrder.setCreateTime(now);
        purchaseOrder.setUpdateTime(now);
        
        // 保存订单
        return this.save(purchaseOrder);
    }
}