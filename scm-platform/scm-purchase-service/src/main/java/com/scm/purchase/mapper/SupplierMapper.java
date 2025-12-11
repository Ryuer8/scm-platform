package com.scm.purchase.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.scm.purchase.entity.Supplier;
import org.apache.ibatis.annotations.Mapper;

/**
 * 供应商表Mapper
 */
@Mapper
public interface SupplierMapper extends BaseMapper<Supplier> {
}