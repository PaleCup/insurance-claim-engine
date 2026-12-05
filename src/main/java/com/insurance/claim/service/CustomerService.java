package com.insurance.claim.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.insurance.claim.entity.Customer;

public interface CustomerService extends IService<Customer> {
    Customer createCustomer(Customer customer);
}
