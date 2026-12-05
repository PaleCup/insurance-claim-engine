package com.insurance.claim.controller;

import com.insurance.claim.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class HealthController {

    @GetMapping("/health")
    public Result<Map<String, Object>> health() {
        Map<String, Object> info = Map.of(
                "service", "insurance-claim-engine",
                "status", "UP",
                "timestamp", LocalDateTime.now().toString()
        );
        return Result.success(info);
    }

    @GetMapping("/health/error")
    public Result<Void> testError() {
        throw new IllegalArgumentException("触发测试异常：理赔参数不合法");
    }
}