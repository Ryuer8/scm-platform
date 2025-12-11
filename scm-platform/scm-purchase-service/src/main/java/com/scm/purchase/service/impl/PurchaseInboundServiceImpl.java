package com.scm.purchase.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.scm.purchase.entity.PurchaseInbound;
import com.scm.purchase.mapper.PurchaseInboundMapper;
import com.scm.purchase.service.IPurchaseInboundService;
import org.springframework.stereotype.Service;

/**
 * 采购入库单Service实现
 */
@Service
public class PurchaseInboundServiceImpl extends ServiceImpl<PurchaseInboundMapper, PurchaseInbound> implements IPurchaseInboundService {
}