package com.insurance.claim.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.insurance.claim.dto.ClaimAuditDTO;
import com.insurance.claim.entity.ClaimOrder;
import com.insurance.claim.entity.Policy;
import com.insurance.claim.enums.ClaimStatus;
import com.insurance.claim.exception.BusinessException;
import com.insurance.claim.mapper.ClaimOrderMapper;
import com.insurance.claim.service.ClaimService;
import com.insurance.claim.service.PolicyService;
import com.insurance.claim.strategy.ClaimCalculator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ClaimServiceImpl extends ServiceImpl<ClaimOrderMapper, ClaimOrder> implements ClaimService {

    private final PolicyService policyService;
    private final Map<String, ClaimCalculator> calculatorMap;

    @Override
    public ClaimOrder submitClaim(ClaimOrder request) {
        // 1. 参数校验
        if (request.getPolicyId() == null) {
            throw new BusinessException(400, "保单ID不能为空");
        }
        if (request.getClaimAmount() == null || request.getClaimAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(400, "申请理赔金额必须大于0");
        }

        // 2. 查询保单并校验状态
        Policy policy = policyService.getById(request.getPolicyId());
        if (policy == null) {
            throw new BusinessException(400, "保单不存在，policyId=" + request.getPolicyId());
        }
        if (!"ACTIVE".equals(policy.getStatus())) {
            throw new BusinessException(400, "保单当前非生效状态，无法理赔: " + policy.getStatus());
        }

        // 3. 生成或校验理赔单号（防重）
        String claimNo = StringUtils.hasText(request.getClaimNo())
                ? request.getClaimNo().trim()
                : "CLM-" + System.currentTimeMillis();
        if (this.exists(new LambdaQueryWrapper<ClaimOrder>().eq(ClaimOrder::getClaimNo, claimNo))) {
            throw new BusinessException(400, "理赔单号已存在: " + claimNo);
        }

        // 4. 策略模式计算核定赔付金额
        ClaimCalculator calculator = calculatorMap.get(policy.getInsuranceType());
        if (calculator == null) {
            throw new BusinessException(400, "不支持的理赔险种策略: " + policy.getInsuranceType());
        }
        BigDecimal approvedAmount = calculator.calculate(policy, request.getClaimAmount());

        // 5. 组装理赔单并落库（初始状态 PENDING_AUDIT）
        ClaimOrder order = new ClaimOrder();
        order.setClaimNo(claimNo);
        order.setPolicyId(policy.getId());
        order.setCustomerId(policy.getCustomerId());
        order.setInsuranceType(policy.getInsuranceType());
        order.setClaimAmount(request.getClaimAmount());
        order.setApprovedAmount(approvedAmount);
        order.setStatus(ClaimStatus.PENDING_AUDIT.name());
        order.setRemark(request.getRemark());
        order.setVersion(0);
        this.save(order);
        return order;
    }

    @Override
    public ClaimOrder auditClaim(Long id, ClaimAuditDTO dto) {
        if (dto == null || !StringUtils.hasText(dto.getTargetStatus())) {
            throw new BusinessException(400, "目标状态 targetStatus 不能为空");
        }

        // 1. 解析目标状态
        ClaimStatus targetStatus = ClaimStatus.fromString(dto.getTargetStatus());
        if (targetStatus == null) {
            throw new BusinessException(400, "非法的理赔状态: " + dto.getTargetStatus());
        }

        // 2. 查询理赔单
        ClaimOrder order = this.getById(id);
        if (order == null) {
            throw new BusinessException(404, "理赔单不存在，id=" + id);
        }

        // 3. 状态机校验
        ClaimStatus currentStatus = ClaimStatus.fromString(order.getStatus());
        if (currentStatus == null || !currentStatus.canTransitTo(targetStatus)) {
            throw new BusinessException(400,
                    String.format("非法状态流转：不允许从 %s 流转到 %s", order.getStatus(), targetStatus.name()));
        }

        // 4. 更新状态（自动触发 MyBatis-Plus 乐观锁校验）
        order.setStatus(targetStatus.name());
        if (StringUtils.hasText(dto.getRemark())) {
            order.setRemark(dto.getRemark().trim());
        }
        boolean updated = this.updateById(order);
        if (!updated) {
            throw new BusinessException(409, "理赔单状态已被并发修改，请刷新后重试");
        }
        return this.getById(id);
    }

    @Override
    public Page<ClaimOrder> pageClaims(long pageNum, long pageSize, String status, Long policyId) {
        LambdaQueryWrapper<ClaimOrder> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(status)) {
            wrapper.eq(ClaimOrder::getStatus, status.trim().toUpperCase());
        }
        if (policyId != null) {
            wrapper.eq(ClaimOrder::getPolicyId, policyId);
        }
        wrapper.orderByDesc(ClaimOrder::getId);
        return this.page(new Page<>(pageNum, pageSize), wrapper);
    }
}
