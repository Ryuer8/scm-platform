package com.scm.purchase.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.scm.purchase.entity.PurchaseInbound;
import org.apache.ibatis.annotations.Mapper;

/**
 * 采购入库单Mapper
 */
@Mapper
public interface PurchaseInboundMapper extends BaseMapper<PurchaseInbound> {
}