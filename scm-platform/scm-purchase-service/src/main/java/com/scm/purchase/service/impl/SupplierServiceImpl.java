package com.scm.purchase.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.scm.purchase.entity.Supplier;
import com.scm.purchase.mapper.SupplierMapper;
import com.scm.purchase.service.ISupplierService;
import org.springframework.stereotype.Service;

/**
 * 供应商表Service实现
 */
@Service
public class SupplierServiceImpl extends ServiceImpl<SupplierMapper, Supplier> implements ISupplierService {
}