package com.insurance.claim.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("claim_order")
public class ClaimOrder {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String claimNo;
    private Long policyId;
    private Long customerId;
    private String insuranceType;
    private BigDecimal claimAmount;
    private BigDecimal approvedAmount;
    private String status;
    private String remark;
    @Version
    private Integer version;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
