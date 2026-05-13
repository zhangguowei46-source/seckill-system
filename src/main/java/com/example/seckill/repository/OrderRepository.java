package com.example.seckill.repository;

import com.example.seckill.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    Optional<Order> findByOrderNo(String orderNo);

    @Query("SELECT COUNT(o) FROM Order o WHERE o.userId = :userId AND o.productId = :productId")
    int countByUserIdAndProductId(@Param("userId") Long userId, @Param("productId") Long productId);

    Optional<Order> findByUserIdAndProductId(@Param("userId") Long userId, @Param("productId") Long productId);
}