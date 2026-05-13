package com.example.seckill.service.impl;

import com.example.seckill.entity.Order;
import com.example.seckill.entity.Product;
import com.example.seckill.repository.OrderRepository;
import com.example.seckill.repository.ProductRepository;
import com.example.seckill.service.SeckillService;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class SeckillServiceImpl implements SeckillService {

    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    private final Cache<String, Boolean> requestIdCache = CacheBuilder.newBuilder()
            .expireAfterWrite(5, TimeUnit.MINUTES)
            .maximumSize(100000)
            .build();

    private final Map<String, Object> orderCache = new ConcurrentHashMap<>();

    @Override
    @Transactional
    public String seckill(Long productId, Long userId, String requestId) {
        if (requestIdCache.getIfPresent(requestId) != null) {
            Order existingOrder = orderRepository.findByUserIdAndProductId(userId, productId).orElse(null);
            if (existingOrder != null) {
                return existingOrder.getOrderNo();
            }
            throw new RuntimeException("重复请求");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("商品不存在"));

        if (!product.getActive()) {
            throw new RuntimeException("商品已下架");
        }

        long currentTime = System.currentTimeMillis();
        if (product.getSeckillStartTime() != null && currentTime < product.getSeckillStartTime()) {
            throw new RuntimeException("秒杀尚未开始");
        }
        if (product.getSeckillEndTime() != null && currentTime > product.getSeckillEndTime()) {
            throw new RuntimeException("秒杀已结束");
        }

        int updated = productRepository.decreaseStock(productId);
        if (updated == 0) {
            throw new RuntimeException("库存不足");
        }

        int count = orderRepository.countByUserIdAndProductId(userId, productId);
        if (count > 0) {
            throw new RuntimeException("同一用户只能购买一次");
        }

        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setProductId(productId);
        order.setPrice(product.getSeckillPrice());
        order.setQuantity(1);
        order.setStatus(1);

        orderRepository.save(order);
        requestIdCache.put(requestId, true);
        orderCache.put(order.getOrderNo(), order);

        log.info("秒杀成功: orderNo={}, userId={}, productId={}", order.getOrderNo(), userId, productId);
        return order.getOrderNo();
    }

    @Override
    public Object queryOrder(String orderNo) {
        Object cached = orderCache.get(orderNo);
        if (cached != null) {
            return cached;
        }

        return orderRepository.findByOrderNo(orderNo)
                .orElseThrow(() -> new RuntimeException("订单不存在"));
    }

    @Override
    @Transactional
    public void resetStock(Long productId, Integer stock) {
        productRepository.resetStock(productId, stock);
    }

    private String generateOrderNo() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 20);
    }
}