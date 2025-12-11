package com.scm.inventory.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.scm.inventory.entity.Inventory;
import com.scm.inventory.mapper.InventoryMapper;
import com.scm.inventory.service.IInventoryService;
import org.springframework.stereotype.Service;

@Service
public class InventoryServiceImpl extends ServiceImpl<InventoryMapper, Inventory> implements IInventoryService {
}
