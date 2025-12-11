package com.scm.sales.controller;

import com.scm.sales.entity.SalesOrder;
import com.scm.sales.entity.SalesOrderItem;
import com.scm.sales.service.ISalesOrderService;
import com.scm.sales.service.ISalesOrderItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;

import java.util.List;

/**
 * 销售订单控制器
 */
@RestController
@RequestMapping("/api/sales/order")
public class SalesOrderController {

    @Autowired
    private ISalesOrderService salesOrderService;

    @Autowired
    private ISalesOrderItemService salesOrderItemService;

    /**
     * 创建销售订单
     * @param orderRequest 订单请求，包含订单头和订单明细列表
     * @return 创建结果
     */
    @PostMapping
    public ResponseEntity<?> createSalesOrder(@RequestBody OrderRequest orderRequest) {
        try {
            // 这里可以添加业务逻辑，比如计算订单金额、生成订单号等
            SalesOrder order = orderRequest.getOrder();
            List<SalesOrderItem> items = orderRequest.getItems();
            
            // 保存订单头
            salesOrderService.save(order);
            
            // 保存订单明细
            if (items != null && !items.isEmpty()) {
                for (SalesOrderItem item : items) {
                    item.setOrderId(order.getId());
                    salesOrderItemService.save(item);
                }
            }
            
            return ResponseEntity.ok().body("销售订单创建成功");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("创建失败：" + e.getMessage());
        }
    }
    
    /**
     * 订单请求DTO
     */
    static class OrderRequest {
        private SalesOrder order;
        private List<SalesOrderItem> items;
        
        public SalesOrder getOrder() {
            return order;
        }
        
        public void setOrder(SalesOrder order) {
            this.order = order;
        }
        
        public List<SalesOrderItem> getItems() {
            return items;
        }
        
        public void setItems(List<SalesOrderItem> items) {
            this.items = items;
        }
    }
}
