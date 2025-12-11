package com.scm.inventory.controller;

import com.scm.inventory.service.IInventoryService;
import com.scm.inventory.service.IInventoryTransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    @Autowired
    private IInventoryService inventoryService;

    @Autowired
    private IInventoryTransactionService inventoryTransactionService;

    @PostMapping("/adjust")
    public ResponseEntity<?> adjustInventory(@RequestBody AdjustRequest adjustRequest) {
        // 这里只是框架，实际逻辑需要根据业务需求实现
        // 包括验证参数、查询当前库存、执行库存调整、记录库存流水等
        return ResponseEntity.ok("库存调整操作已接收");
    }

    // 库存调整请求参数类
    static class AdjustRequest {
        private Long warehouseId;        // 仓库ID
        private Long skuId;              // SKU ID
        private BigDecimal quantity;     // 变动数量
        private Integer transactionType; // 变动类型（1:采购入库，2:销售出库，3:盘盈，4:盘亏，5:调拨出，6:调拨入等）
        private String businessOrderNo;  // 业务单号
        private String operator;         // 操作人
        private String remark;           // 备注

        // getter和setter方法
        public Long getWarehouseId() {
            return warehouseId;
        }

        public void setWarehouseId(Long warehouseId) {
            this.warehouseId = warehouseId;
        }

        public Long getSkuId() {
            return skuId;
        }

        public void setSkuId(Long skuId) {
            this.skuId = skuId;
        }

        public BigDecimal getQuantity() {
            return quantity;
        }

        public void setQuantity(BigDecimal quantity) {
            this.quantity = quantity;
        }

        public Integer getTransactionType() {
            return transactionType;
        }

        public void setTransactionType(Integer transactionType) {
            this.transactionType = transactionType;
        }

        public String getBusinessOrderNo() {
            return businessOrderNo;
        }

        public void setBusinessOrderNo(String businessOrderNo) {
            this.businessOrderNo = businessOrderNo;
        }

        public String getOperator() {
            return operator;
        }

        public void setOperator(String operator) {
            this.operator = operator;
        }

        public String getRemark() {
            return remark;
        }

        public void setRemark(String remark) {
            this.remark = remark;
        }
    }
}
