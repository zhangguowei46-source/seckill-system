package com.example.seckill.controller;

import com.example.seckill.annotation.RateLimit;
import com.example.seckill.service.SeckillService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/seckill")
@RequiredArgsConstructor
@Slf4j
public class SeckillController {

    private final SeckillService seckillService;

    @PostMapping("/{productId}")
    @RateLimit
    public ResponseEntity<Map<String, Object>> seckill(
            @PathVariable Long productId,
            @RequestParam Long userId,
            @RequestHeader(value = "X-Request-Id", required = false) String requestId) {

        Map<String, Object> result = new HashMap<>();
        try {
            if (requestId == null || requestId.isEmpty()) {
                requestId = java.util.UUID.randomUUID().toString();
            }
            String orderNo = seckillService.seckill(productId, userId, requestId);
            result.put("code", 200);
            result.put("message", "success");
            result.put("orderNo", orderNo);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            result.put("code", 400);
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @GetMapping("/order/{orderNo}")
    public ResponseEntity<Map<String, Object>> queryOrder(@PathVariable String orderNo) {
        Map<String, Object> result = new HashMap<>();
        try {
            Object order = seckillService.queryOrder(orderNo);
            result.put("code", 200);
            result.put("message", "success");
            result.put("data", order);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            result.put("code", 400);
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @PostMapping("/reset/{productId}")
    public ResponseEntity<Map<String, Object>> resetStock(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "100") Integer stock) {
        Map<String, Object> result = new HashMap<>();
        try {
            seckillService.resetStock(productId, stock);
            result.put("code", 200);
            result.put("message", "success");
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            result.put("code", 400);
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }
}