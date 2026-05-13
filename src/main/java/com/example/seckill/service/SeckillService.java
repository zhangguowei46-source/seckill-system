package com.example.seckill.service;

public interface SeckillService {

    String seckill(Long productId, Long userId, String requestId);

    Object queryOrder(String orderNo);

    void resetStock(Long productId, Integer stock);
}