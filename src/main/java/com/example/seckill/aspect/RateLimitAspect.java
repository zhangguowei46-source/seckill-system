package com.example.seckill.aspect;

import com.example.seckill.config.RateLimitConfig;
import com.google.common.util.concurrent.RateLimiter;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.io.IOException;

@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class RateLimitAspect {

    private final RateLimitConfig rateLimitConfig;

    private final RateLimiter rateLimiter = RateLimiter.create(100);

    @Around("@annotation(com.example.seckill.annotation.RateLimit)")
    public Object rateLimit(ProceedingJoinPoint joinPoint) throws Throwable {
        if (!rateLimiter.tryAcquire()) {
            log.warn("请求被限流");
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletResponse response = attributes.getResponse();
                if (response != null) {
                    response.setStatus(429);
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write("{\"code\": 429, \"message\": \"请求过于频繁\"}");
                    return null;
                }
            }
            throw new RuntimeException("请求过于频繁");
        }
        return joinPoint.proceed();
    }

    public void updateRateLimit(int qps) {
        rateLimiter.setRate(qps);
    }
}