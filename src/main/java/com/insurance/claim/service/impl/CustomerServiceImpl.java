package com.insurance.claim.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.insurance.claim.entity.Customer;
import com.insurance.claim.exception.BusinessException;
import com.insurance.claim.mapper.CustomerMapper;
import com.insurance.claim.service.CustomerService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class CustomerServiceImpl extends ServiceImpl<CustomerMapper, Customer> implements CustomerService {

    @Override
    public Customer createCustomer(Customer customer) {
        if (!StringUtils.hasText(customer.getName())
                || !StringUtils.hasText(customer.getIdCard())
                || !StringUtils.hasText(customer.getPhone())) {
            throw new BusinessException(400, "客户姓名、身份证号和手机号不能为空");
        }

        String name = customer.getName().trim();
        String idCard = customer.getIdCard().trim();
        String phone = customer.getPhone().trim();

        boolean exists1 = this.exists(new LambdaQueryWrapper<Customer>()
                .eq(Customer::getIdCard, idCard));
        if (exists1) {
            throw new BusinessException(400, "该身份证号对应的客户已存在: " + idCard);
        }
        boolean exists2 = this.exists(new LambdaQueryWrapper<Customer>()
                .eq(Customer::getPhone, phone));
        if (exists2) {
            throw new BusinessException(400, "该手机号对应的客户已存在: " + phone);
        }

        Customer newCustomer = new Customer();
        newCustomer.setName(name);
        newCustomer.setIdCard(idCard);
        newCustomer.setPhone(phone);
        this.save(newCustomer);
        return newCustomer;
    }
}