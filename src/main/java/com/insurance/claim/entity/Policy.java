package com.insurance.claim.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("policy")
public class Policy {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String policyNo;
    private Long customerId;
    private String insuranceType;
    private BigDecimal coverageAmount;
    private BigDecimal deductible;
    private String status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}