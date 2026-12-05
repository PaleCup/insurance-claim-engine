package com.insurance.claim.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.insurance.claim.entity.Policy;

public interface PolicyService extends IService<Policy> {
    Policy createPolicy(Policy policy);
}
