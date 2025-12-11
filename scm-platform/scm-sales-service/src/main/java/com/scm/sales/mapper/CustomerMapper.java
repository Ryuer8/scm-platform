package com.scm.sales.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.scm.sales.entity.Customer;
import org.apache.ibatis.annotations.Mapper;

/**
 * 客户信息表Mapper
 */
@Mapper
public interface CustomerMapper extends BaseMapper<Customer> {
}