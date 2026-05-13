package com.example.seckill;

import com.example.seckill.entity.Order;
import com.example.seckill.entity.Product;
import com.example.seckill.repository.OrderRepository;
import com.example.seckill.repository.ProductRepository;
import com.example.seckill.service.SeckillService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class SeckillApplicationTests {

    @Autowired
    private SeckillService seckillService;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    private Long productId;

    @BeforeEach
    void setUp() {
        if (productRepository.count() == 0) {
            Product product = new Product();
            product.setName("Test Product");
            product.setStock(10);
            product.setPrice(1000L);
            product.setSeckillPrice(100L);
            product.setActive(true);
            product = productRepository.save(product);
            productId = product.getId();
        } else {
            productId = productRepository.findAll().get(0).getId();
            productRepository.resetStock(productId, 10);
        }
        orderRepository.deleteAll();
    }

    @Test
    void testSeckillSuccess() {
        String orderNo = seckillService.seckill(productId, 1L, "test-req-1");
        assertNotNull(orderNo);
        assertTrue(orderNo.length() > 0);
        
        Product product = productRepository.findById(productId).get();
        assertEquals(9, product.getStock());
        
        Order order = orderRepository.findByOrderNo(orderNo).get();
        assertEquals(1L, order.getUserId());
        assertEquals(productId, order.getProductId());
    }

    @Test
    void testStockOverSell() {
        for (int i = 1; i <= 10; i++) {
            String orderNo = seckillService.seckill(productId, (long) i, "test-req-" + i);
            assertNotNull(orderNo);
        }
        
        assertThrows(RuntimeException.class, () -> {
            seckillService.seckill(productId, 100L, "test-req-over");
        });
        
        Product product = productRepository.findById(productId).get();
        assertEquals(0, product.getStock());
    }

    @Test
    void testDuplicateOrder() {
        String orderNo1 = seckillService.seckill(productId, 1L, "test-req-dup-1");
        assertNotNull(orderNo1);
        
        assertThrows(RuntimeException.class, () -> {
            seckillService.seckill(productId, 1L, "test-req-dup-2");
        });
    }

    @Test
    void testIdempotency() {
        String requestId = "test-idempotency";
        String orderNo1 = seckillService.seckill(productId, 1L, requestId);
        assertNotNull(orderNo1);
        
        String orderNo2 = seckillService.seckill(productId, 1L, requestId);
        assertEquals(orderNo1, orderNo2);
        
        Product product = productRepository.findById(productId).get();
        assertEquals(9, product.getStock());
    }

    @Test
    void testQueryOrder() {
        String orderNo = seckillService.seckill(productId, 1L, "test-query");
        Object order = seckillService.queryOrder(orderNo);
        assertNotNull(order);
    }

    @Test
    void testQueryNonExistentOrder() {
        assertThrows(RuntimeException.class, () -> {
            seckillService.queryOrder("non-existent-order");
        });
    }
}