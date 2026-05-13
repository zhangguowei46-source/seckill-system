package com.example.seckill.config;

import com.example.seckill.entity.Product;
import com.example.seckill.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final ProductRepository productRepository;

    @Override
    public void run(String... args) {
        if (productRepository.count() == 0) {
            Product product = new Product();
            product.setName("秒杀商品-限量版");
            product.setStock(100);
            product.setPrice(10000L);
            product.setSeckillPrice(100L);
            product.setSeckillStartTime(System.currentTimeMillis() - 1000);
            product.setSeckillEndTime(System.currentTimeMillis() + 3600000);
            product.setActive(true);
            productRepository.save(product);
            log.info("初始化秒杀商品完成，ID: {}, 库存: {}", product.getId(), product.getStock());
        }
    }
}