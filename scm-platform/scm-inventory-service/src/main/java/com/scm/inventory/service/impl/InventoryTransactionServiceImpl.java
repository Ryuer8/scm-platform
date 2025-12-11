package com.scm.inventory.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.scm.inventory.entity.InventoryTransaction;
import com.scm.inventory.mapper.InventoryTransactionMapper;
import com.scm.inventory.service.IInventoryTransactionService;
import org.springframework.stereotype.Service;

@Service
public class InventoryTransactionServiceImpl extends ServiceImpl<InventoryTransactionMapper, InventoryTransaction> implements IInventoryTransactionService {
}
