package com.scm.purchase.controller;

import com.scm.purchase.entity.PurchaseInbound;
import com.scm.purchase.service.IPurchaseInboundService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 采购入库单控制器
 */
@RestController
@RequestMapping("/api/purchase/inbound")
public class PurchaseInboundController {

    @Autowired
    private IPurchaseInboundService purchaseInboundService;

    /**
     * 创建采购入库单
     * @param purchaseInbound 采购入库单信息
     * @return 创建结果
     */
    @PostMapping
    public ResponseEntity<?> createPurchaseInbound(@RequestBody PurchaseInbound purchaseInbound) {
        try {
            // 生成入库单号
            String inboundNo = "IN" + LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
            purchaseInbound.setInboundNo(inboundNo);
            
            // 设置入库时间
            LocalDateTime now = LocalDateTime.now();
            purchaseInbound.setInboundTime(now);
            purchaseInbound.setCreateTime(now);
            
            boolean result = purchaseInboundService.save(purchaseInbound);
            if (result) {
                return ResponseEntity.ok().body("采购入库单创建成功");
            } else {
                return ResponseEntity.badRequest().body("采购入库单创建失败");
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("创建失败：" + e.getMessage());
        }
    }
}