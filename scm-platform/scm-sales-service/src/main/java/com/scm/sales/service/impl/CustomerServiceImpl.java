package com.scm.sales.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.scm.sales.entity.Customer;
import com.scm.sales.mapper.CustomerMapper;
import com.scm.sales.service.ICustomerService;
import org.springframework.stereotype.Service;

/**
 * 客户信息服务实现
 */
@Service
public class CustomerServiceImpl extends ServiceImpl<CustomerMapper, Customer> implements ICustomerService {
}
