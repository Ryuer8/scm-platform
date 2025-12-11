package com.scm.purchase.controller;

import com.scm.purchase.entity.PurchaseOrder;
import com.scm.purchase.service.IPurchaseOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;

/**
 * 采购订单控制器
 */
@RestController
@RequestMapping("/api/purchase/order")
public class PurchaseOrderController {

    @Autowired
    private IPurchaseOrderService purchaseOrderService;

    /**
     * 创建采购订单
     * @param purchaseOrder 采购订单信息
     * @return 创建结果
     */
    @PostMapping
    public ResponseEntity<?> createPurchaseOrder(@RequestBody PurchaseOrder purchaseOrder) {
        try {
            boolean result = purchaseOrderService.createPurchaseOrder(purchaseOrder);
            if (result) {
                return ResponseEntity.ok().body("采购订单创建成功");
            } else {
                return ResponseEntity.badRequest().body("采购订单创建失败");
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("创建失败：" + e.getMessage());
        }
    }
}